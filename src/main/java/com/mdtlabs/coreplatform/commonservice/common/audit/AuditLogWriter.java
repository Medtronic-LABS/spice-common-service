package com.mdtlabs.coreplatform.commonservice.common.audit;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.EntityManagerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.AuditLog;
import com.mdtlabs.coreplatform.commonservice.common.repository.AuditLogRepository;

/**
 * <p>
 * Persists {@code audit_log} rows without being able to affect the business transaction
 * (UHIS-1526).
 * </p>
 * <p>
 * Saving through a repository from inside the business transaction is not fail-soft: the
 * repository's {@code @Transactional} proxy marks the shared transaction rollback-only on any
 * exception (and PostgreSQL aborts the transaction), so a failed audit insert would fail the
 * user's save at commit even if the exception is caught. Instead, rows are buffered on the
 * current transaction and written <em>after it commits</em>, in their own short
 * {@code REQUIRES_NEW} transaction, with failures logged and swallowed. As a side effect, a
 * change that rolls back leaves no audit row.
 * </p>
 * <p>
 * Trade-off: the audit rows are no longer atomic with the change - if the process dies between
 * the business commit and the audit write, that change is not audited.
 * </p>
 * <p>
 * Outside any transaction the row is written immediately in its own transaction.
 * </p>
 */
@Component
public class AuditLogWriter {

    private static final Object BUFFER_KEY = new Object();

    private final AuditLogRepository auditLogRepository;

    private final TransactionOperations newTransaction;

    @Autowired
    public AuditLogWriter(AuditLogRepository auditLogRepository, EntityManagerFactory entityManagerFactory) {
        this(auditLogRepository, requiresNew(entityManagerFactory));
    }

    AuditLogWriter(AuditLogRepository auditLogRepository, TransactionOperations newTransaction) {
        this.auditLogRepository = auditLogRepository;
        this.newTransaction = newTransaction;
    }

    private static TransactionOperations requiresNew(EntityManagerFactory entityManagerFactory) {
        TransactionTemplate template = new TransactionTemplate(new JpaTransactionManager(entityManagerFactory));
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return template;
    }

    /**
     * Queues the row for writing once the current transaction commits, or writes it now when
     * no transaction is active.
     */
    public void submit(AuditLog auditLog) {
        submit(List.of(auditLog));
    }

    /**
     * Queues the rows for writing once the current transaction commits, or writes them now
     * when no transaction is active.
     */
    public void submit(List<AuditLog> auditLogs) {
        if (auditLogs == null || auditLogs.isEmpty()) {
            return;
        }
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            persist(new ArrayList<>(auditLogs));
            return;
        }
        Object existing = TransactionSynchronizationManager.getResource(BUFFER_KEY);
        if (existing instanceof PendingRows pending) {
            pending.rows.addAll(auditLogs);
            return;
        }
        PendingRows pending = new PendingRows();
        pending.rows.addAll(auditLogs);
        TransactionSynchronizationManager.bindResource(BUFFER_KEY, pending);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                persist(pending.rows);
            }

            @Override
            public void afterCompletion(int status) {
                TransactionSynchronizationManager.unbindResourceIfPossible(BUFFER_KEY);
            }
        });
    }

    /**
     * The context carries the tenant as a primitive {@code long}, so "no tenant" arrives as
     * {@code 0}; store that as NULL (as {@code TenantEntityListener} does) rather than as a
     * tenant id that matches nothing.
     */
    public static Long tenantOrNull(long tenantId) {
        return tenantId == 0L ? null : tenantId;
    }

    /**
     * Test hook: drops any buffer left bound when a test ends a transaction without completing it.
     */
    static void reset() {
        TransactionSynchronizationManager.unbindResourceIfPossible(BUFFER_KEY);
    }

    private void persist(List<AuditLog> rows) {
        try {
            newTransaction.executeWithoutResult(status -> auditLogRepository.saveAll(rows));
        } catch (Exception exception) {
            Logger.logError(String.format("audit_log write failed for %d row(s), first entity=%s id=%s",
                    rows.size(), rows.get(0).getEntity(), rows.get(0).getEntityId()), exception);
        }
    }

    private static final class PendingRows {
        private final List<AuditLog> rows = new ArrayList<>();
    }
}

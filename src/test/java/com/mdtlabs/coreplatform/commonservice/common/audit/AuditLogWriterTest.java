package com.mdtlabs.coreplatform.commonservice.common.audit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.UnexpectedRollbackException;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.AuditLog;
import com.mdtlabs.coreplatform.commonservice.common.repository.AuditLogRepository;

/**
 * Unit tests for {@link AuditLogWriter} (UHIS-1526). A real transaction template and
 * synchronization lifecycle (over an in-memory transaction manager) is used so that commit,
 * rollback and rollback-only behaviour is genuinely exercised.
 */
class AuditLogWriterTest {

    /** Minimal in-memory transaction manager supporting nested REQUIRES_NEW. */
    private static final class StubTransactionManager extends AbstractPlatformTransactionManager {
        int begun;
        int committed;
        int rolledBack;
        private Object current;

        @Override
        protected Object doGetTransaction() {
            return current != null ? current : new Object();
        }

        @Override
        protected boolean isExistingTransaction(Object transaction) {
            return current != null && transaction == current;
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
            current = transaction;
            begun++;
        }

        @Override
        protected Object doSuspend(Object transaction) {
            Object suspended = current;
            current = null;
            return suspended;
        }

        @Override
        protected void doResume(Object transaction, Object suspendedResources) {
            current = suspendedResources;
        }

        @Override
        protected void doCommit(DefaultTransactionStatus status) {
            committed++;
            current = null;
        }

        @Override
        protected void doRollback(DefaultTransactionStatus status) {
            rolledBack++;
            current = null;
        }
    }

    private final AuditLogRepository repository = mock(AuditLogRepository.class);
    private final StubTransactionManager transactionManager = new StubTransactionManager();
    private final TransactionTemplate businessTransaction = new TransactionTemplate(transactionManager);
    private final TransactionTemplate auditTransaction = requiresNew();
    private final AuditLogWriter writer = new AuditLogWriter(repository, auditTransaction);

    private TransactionTemplate requiresNew() {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return template;
    }

    @AfterEach
    void cleanUp() {
        AuditLogWriter.reset();
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    private AuditLog row(long id) {
        AuditLog auditLog = new AuditLog();
        auditLog.setEntity("SampleEntity");
        auditLog.setEntityId(id);
        auditLog.setAction("UPDATE");
        return auditLog;
    }

    @Test
    void writesImmediatelyOutsideATransaction() {
        writer.submit(row(1L));

        verify(repository).saveAll(anyList());
    }

    @Test
    void nothingIsWrittenUntilTheBusinessTransactionCommits() {
        businessTransaction.executeWithoutResult(status -> {
            writer.submit(row(1L));
            verify(repository, never()).saveAll(anyList());
        });

        verify(repository).saveAll(List.of(row(1L)));
    }

    @Test
    void allRowsOfOneTransactionAreWrittenInASingleBatch() {
        businessTransaction.executeWithoutResult(status -> {
            writer.submit(row(1L));
            writer.submit(List.of(row(2L), row(3L)));
        });

        verify(repository, times(1)).saveAll(List.of(row(1L), row(2L), row(3L)));
    }

    @Test
    void rolledBackChangeLeavesNoAuditRow() {
        assertThrows(IllegalStateException.class, () -> businessTransaction.executeWithoutResult(status -> {
            writer.submit(row(1L));
            throw new IllegalStateException("business failure");
        }));

        verify(repository, never()).saveAll(anyList());
    }

    @Test
    void failedAuditWriteDoesNotFailOrRollBackTheBusinessTransaction() {
        doThrow(new RuntimeException("audit_log table missing")).when(repository).saveAll(anyList());

        assertDoesNotThrow(() -> businessTransaction.executeWithoutResult(status -> writer.submit(row(1L))));

        // The business transaction committed; only the separate audit transaction rolled back.
        org.junit.jupiter.api.Assertions.assertEquals(2, transactionManager.begun);
        org.junit.jupiter.api.Assertions.assertEquals(1, transactionManager.committed);
        org.junit.jupiter.api.Assertions.assertEquals(1, transactionManager.rolledBack);
    }

    @Test
    void auditWriteRunsInItsOwnTransaction() {
        businessTransaction.executeWithoutResult(status -> writer.submit(row(1L)));

        // one business transaction + one REQUIRES_NEW audit transaction, both committed
        org.junit.jupiter.api.Assertions.assertEquals(2, transactionManager.begun);
        org.junit.jupiter.api.Assertions.assertEquals(2, transactionManager.committed);
    }

    @Test
    void tenantOrNullMapsZeroToNull() {
        org.junit.jupiter.api.Assertions.assertNull(AuditLogWriter.tenantOrNull(0L));
        org.junit.jupiter.api.Assertions.assertEquals(7L, AuditLogWriter.tenantOrNull(7L));
    }

    @Test
    void ignoresNullAndEmptyInput() {
        writer.submit((List<AuditLog>) null);
        writer.submit(List.of());

        verify(repository, never()).saveAll(anyList());
    }

    @Test
    void unexpectedRollbackExceptionIsNotRaisedByAuditFailures() {
        doThrow(new RuntimeException("boom")).when(repository).saveAll(anyList());
        TransactionStatus[] holder = new TransactionStatus[1];

        try {
            businessTransaction.executeWithoutResult(status -> {
                holder[0] = status;
                writer.submit(row(1L));
            });
        } catch (UnexpectedRollbackException exception) {
            org.junit.jupiter.api.Assertions.fail("audit failure must not mark the business transaction rollback-only");
        }
    }
}

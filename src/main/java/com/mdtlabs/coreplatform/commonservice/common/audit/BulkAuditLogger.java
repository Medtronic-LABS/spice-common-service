package com.mdtlabs.coreplatform.commonservice.common.audit;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.AuditLog;

/**
 * <p>
 * Writes {@code audit_log} rows for bulk {@code @Modifying} / native updates, which bypass the
 * Hibernate listener (UHIS-1526). The caller snapshots the affected rows' old values before
 * running the bulk update and passes the new values here afterwards; one row is written per
 * affected entity, so the trail matches what the listener would have produced.
 * </p>
 * <p>
 * Rows are handed to {@link AuditLogWriter}, which writes them after the business transaction
 * commits, so an audit failure never rolls back the business transaction.
 * </p>
 */
@Component
public class BulkAuditLogger {

    private static final String OLD = "old";
    private static final String NEW = "new";

    private final AuditLogWriter auditLogWriter;

    @Autowired
    public BulkAuditLogger(AuditLogWriter auditLogWriter) {
        this.auditLogWriter = auditLogWriter;
    }

    /**
     * Records an UPDATE row for every entity whose old state differs from {@code newState}.
     *
     * @param entity        simple entity name, e.g. {@code ShasthyaShebika}
     * @param oldStateById  entity id -> (field -> old value), captured before the bulk update
     * @param newState      field -> new value applied to every affected entity
     * @param actingUserId  the user who performed the update; falls back to the user context
     */
    public void recordUpdate(String entity, Map<Long, Map<String, Object>> oldStateById,
                             Map<String, Object> newState, Long actingUserId) {
        if (oldStateById == null || oldStateById.isEmpty() || newState == null || newState.isEmpty()) {
            return;
        }
        try {
            UserContextDTO userDto = UserContextHolder.getUserDto();
            Long changedBy = actingUserId != null ? actingUserId : userIdOf(userDto);
            Long tenantId = userDto == null ? null : AuditLogWriter.tenantOrNull(userDto.getTenantId());
            UUID changesetId = AuditChangeset.currentId();
            List<AuditLog> rows = new ArrayList<>();
            for (Map.Entry<Long, Map<String, Object>> row : oldStateById.entrySet()) {
                Map<String, Map<String, Object>> changes = diffOf(row.getValue(), newState);
                if (changes.isEmpty()) {
                    continue;
                }
                AuditLog auditLog = new AuditLog();
                auditLog.setEntity(entity);
                auditLog.setEntityId(row.getKey());
                auditLog.setAction(Constants.UPDATE.toUpperCase());
                auditLog.setChangedBy(changedBy);
                auditLog.setTenantId(tenantId);
                auditLog.setChanges(changes);
                auditLog.setChangesetId(changesetId);
                rows.add(auditLog);
            }
            auditLogWriter.submit(rows);
        } catch (Exception exception) {
            Logger.logError(String.format("audit_log bulk write failed for %s (%d rows)", entity,
                    oldStateById.size()), exception);
        }
    }

    private static Long userIdOf(UserContextDTO userDto) {
        return userDto == null ? null : userDto.getId();
    }

    /**
     * @return {@code field -> {old, new}} for every field of {@code newState} whose value differs
     * from the entity's old state
     */
    private static Map<String, Map<String, Object>> diffOf(Map<String, Object> oldState,
                                                           Map<String, Object> newState) {
        Map<String, Map<String, Object>> changes = new LinkedHashMap<>();
        for (Map.Entry<String, Object> field : newState.entrySet()) {
            Object previous = oldState == null ? null : oldState.get(field.getKey());
            if (!Objects.equals(previous, field.getValue())) {
                Map<String, Object> diff = new LinkedHashMap<>();
                diff.put(OLD, previous);
                diff.put(NEW, field.getValue());
                changes.put(field.getKey(), diff);
            }
        }
        return changes;
    }
}

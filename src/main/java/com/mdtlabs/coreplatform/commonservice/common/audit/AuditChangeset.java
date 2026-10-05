package com.mdtlabs.coreplatform.commonservice.common.audit;

import java.util.UUID;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * <p>
 * Groups {@code audit_log} rows written in the same transaction under one {@code changeset_id}
 * (UHIS-1526), so a single logical save - e.g. "Edit SK" deactivating several SS - can be read
 * back as one event. The id is created lazily on the first audit write in a transaction and
 * released when the transaction completes. Outside a transaction there is no changeset.
 * </p>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AuditChangeset {

    private static final Object RESOURCE_KEY = new Object();

    /**
     * @return the current transaction's changeset id, creating it on first use; {@code null}
     * when no transaction synchronization is active
     */
    public static UUID currentId() {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return null;
        }
        Object existing = TransactionSynchronizationManager.getResource(RESOURCE_KEY);
        if (existing instanceof UUID changesetId) {
            return changesetId;
        }
        UUID changesetId = UUID.randomUUID();
        TransactionSynchronizationManager.bindResource(RESOURCE_KEY, changesetId);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                TransactionSynchronizationManager.unbindResourceIfPossible(RESOURCE_KEY);
            }
        });
        return changesetId;
    }

    /** Test hook: drops any bound id when a test ends a transaction without completing it. */
    static void reset() {
        TransactionSynchronizationManager.unbindResourceIfPossible(RESOURCE_KEY);
    }
}

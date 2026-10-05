package com.mdtlabs.coreplatform.commonservice.common.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Unit tests for {@link AuditChangeset} (UHIS-1526).
 */
class AuditChangesetTest {

    @AfterEach
    void cleanUp() {
        AuditChangeset.reset();
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void noChangesetOutsideATransaction() {
        assertNull(AuditChangeset.currentId());
    }

    @Test
    void sameIdWithinOneTransaction() {
        TransactionSynchronizationManager.initSynchronization();

        UUID first = AuditChangeset.currentId();

        assertNotNull(first);
        assertEquals(first, AuditChangeset.currentId());
    }

    @Test
    void newIdForEachTransactionAndReleasedOnCompletion() {
        TransactionSynchronizationManager.initSynchronization();
        UUID first = AuditChangeset.currentId();
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(sync -> sync.afterCompletion(TransactionSynchronization.STATUS_COMMITTED));
        TransactionSynchronizationManager.clearSynchronization();

        TransactionSynchronizationManager.initSynchronization();
        UUID second = AuditChangeset.currentId();

        assertNotEquals(first, second);
    }
}

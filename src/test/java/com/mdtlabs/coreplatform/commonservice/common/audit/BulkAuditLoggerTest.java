package com.mdtlabs.coreplatform.commonservice.common.audit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.AuditLog;

/**
 * Unit tests for {@link BulkAuditLogger} (UHIS-1526).
 */
class BulkAuditLoggerTest {

    private final AuditLogWriter repository = mock(AuditLogWriter.class);
    private final BulkAuditLogger logger = new BulkAuditLogger(repository);

    @SuppressWarnings("unchecked")
    private List<AuditLog> captureSaved() {
        ArgumentCaptor<List<AuditLog>> captor = ArgumentCaptor.forClass(List.class);
        verify(repository).submit(captor.capture());
        return captor.getValue();
    }

    @Test
    void writesOneUpdateRowPerEntityWithOldAndNew() {
        logger.recordUpdate("ShasthyaShebika",
                Map.of(1L, Map.of("isActive", true, "isDeleted", false),
                        2L, Map.of("isActive", false, "isDeleted", false)),
                Map.of("isActive", false, "isDeleted", true), 7L);

        List<AuditLog> saved = captureSaved();
        assertEquals(2, saved.size());
        AuditLog first = saved.stream().filter(a -> a.getEntityId() == 1L).findFirst().orElseThrow();
        assertEquals("UPDATE", first.getAction());
        assertEquals("ShasthyaShebika", first.getEntity());
        assertEquals(7L, first.getChangedBy());
        assertEquals(true, first.getChanges().get("isActive").get("old"));
        assertEquals(false, first.getChanges().get("isActive").get("new"));
        assertEquals(false, first.getChanges().get("isDeleted").get("old"));
        assertEquals(true, first.getChanges().get("isDeleted").get("new"));
    }

    @Test
    void omitsUnchangedFieldsAndSkipsEntitiesWithNoChange() {
        logger.recordUpdate("SsSubVillage",
                Map.of(1L, Map.of("isActive", true), 2L, Map.of("isActive", false)),
                Map.of("isActive", false), null);

        List<AuditLog> saved = captureSaved();
        assertEquals(1, saved.size());
        assertEquals(1L, saved.get(0).getEntityId());
        assertNull(saved.get(0).getChangedBy());
    }

    @Test
    void allRowsOfOneCallShareTheTransactionChangesetId() {
        org.springframework.transaction.support.TransactionSynchronizationManager.initSynchronization();
        try {
            logger.recordUpdate("ShasthyaShebika",
                    Map.of(1L, Map.of("isActive", true), 2L, Map.of("isActive", true), 3L, Map.of("isActive", true)),
                    Map.of("isActive", false), 7L);

            List<AuditLog> saved = captureSaved();
            java.util.UUID id = saved.get(0).getChangesetId();
            org.junit.jupiter.api.Assertions.assertNotNull(id);
            assertEquals(3, saved.stream().filter(a -> id.equals(a.getChangesetId())).count());
        } finally {
            org.springframework.transaction.support.TransactionSynchronizationManager.clearSynchronization();
            AuditChangeset.reset();
        }
    }

    @Test
    void zeroTenantIsStoredAsNull() {
        com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO userContext =
                new com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO();
        userContext.setId(5L);
        userContext.setTenantId(0L);
        com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder.setUserDto(userContext);
        try {
            logger.recordUpdate("SsSubVillage", Map.of(1L, Map.of("isActive", true)), Map.of("isActive", false), null);

            List<AuditLog> saved = captureSaved();
            assertNull(saved.get(0).getTenantId());
            assertEquals(5L, saved.get(0).getChangedBy());
        } finally {
            com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder.clear();
        }
    }

    @Test
    void doesNothingForEmptyInput() {
        logger.recordUpdate("SsSubVillage", Map.of(), Map.of("isActive", false), 1L);
        logger.recordUpdate("SsSubVillage", null, Map.of("isActive", false), 1L);
        logger.recordUpdate("SsSubVillage", Map.of(1L, Map.of("isActive", true)), Map.of(), 1L);

        verify(repository, never()).submit(anyList());
    }

    @Test
    void writeFailureIsSwallowedNotRethrown() {
        doThrow(new RuntimeException("db down")).when(repository).submit(anyList());

        assertDoesNotThrow(() -> logger.recordUpdate("ShasthyaShebika", Map.of(1L, Map.of("isActive", true)),
                Map.of("isActive", false), 1L));

        verify(repository).submit(anyList());
    }
}

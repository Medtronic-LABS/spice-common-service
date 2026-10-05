package com.mdtlabs.coreplatform.commonservice.common.audit;

import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Audit;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.AuditLog;
import org.hibernate.event.spi.EventSource;
import org.hibernate.event.spi.PostDeleteEvent;
import org.hibernate.event.spi.PostInsertEvent;
import org.hibernate.event.spi.PostUpdateEvent;
import org.hibernate.persister.entity.EntityPersister;
import org.hibernate.type.Type;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link AuditLogListener} (UHIS-1526).
 */
@ExtendWith(MockitoExtension.class)
class AuditLogListenerTest {

    private final AuditLogWriter auditLogWriter = mock(AuditLogWriter.class);
    private final AuditLogListener auditLogListener = new AuditLogListener(auditLogWriter);

    /** A plain, non-restricted stand-in entity. */
    private static class SampleEntity {
    }

    @AfterEach
    void clearContext() {
        UserContextHolder.clear();
    }

    private EntityPersister persisterWith(String... propertyNames) {
        EntityPersister persister = mock(EntityPersister.class);
        when(persister.getPropertyNames()).thenReturn(propertyNames);
        return persister;
    }

    private AuditLog captureSaved() {
        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogWriter).submit(captor.capture());
        return captor.getValue();
    }

    @Test
    void onPostInsertRecordsNonNullNonDeniedFields() {
        EntityPersister persister = persisterWith("name", "updatedAt", "status");
        Object[] state = {"Alice", new Date(), null};
        PostInsertEvent event = new PostInsertEvent(new SampleEntity(), "1", state, persister, null);

        auditLogListener.onPostInsert(event);

        AuditLog saved = captureSaved();
        assertEquals("SampleEntity", saved.getEntity());
        assertEquals(1L, saved.getEntityId());
        assertEquals("CREATE", saved.getAction());
        // "updatedAt" is denylisted, "status" is null -> only "name" is recorded.
        assertEquals(1, saved.getChanges().size());
        assertTrue(saved.getChanges().containsKey("name"));
        assertNull(saved.getChanges().get("name").get("old"));
        assertEquals("Alice", saved.getChanges().get("name").get("new"));
    }

    @Test
    void onPostInsertSkipsRestrictedEntity() {
        // Audit is annotated @RestrictAudit.
        PostInsertEvent event = new PostInsertEvent(new Audit(), "1", new Object[]{}, mock(EntityPersister.class), null);

        auditLogListener.onPostInsert(event);

        verify(auditLogWriter, never()).submit(any(AuditLog.class));
    }

    @Test
    void onPostUpdateCapturesChangesAndNullTransitions() {
        EntityPersister persister = persisterWith("name", "phone", "email", "updatedAt");
        Object[] previous = {"Alice", "123", null, new Date(0)};
        Object[] current = {"Alice", null, "a@b.com", new Date()};
        PostUpdateEvent event = new PostUpdateEvent(new SampleEntity(), "5", current, previous, null, persister, null);

        auditLogListener.onPostUpdate(event);

        AuditLog saved = captureSaved();
        assertEquals("UPDATE", saved.getAction());
        assertEquals(5L, saved.getEntityId());
        Map<String, Map<String, Object>> changes = saved.getChanges();
        // name unchanged -> skipped; updatedAt denied -> skipped.
        assertFalse(changes.containsKey("name"));
        assertFalse(changes.containsKey("updatedAt"));
        // value -> null captured.
        assertEquals("123", changes.get("phone").get("old"));
        assertNull(changes.get("phone").get("new"));
        // null -> value captured.
        assertNull(changes.get("email").get("old"));
        assertEquals("a@b.com", changes.get("email").get("new"));
        assertEquals(2, changes.size());
    }

    @Test
    void onPostUpdateWithNoRealChangesDoesNotSave() {
        EntityPersister persister = persisterWith("name", "updatedAt");
        Object[] previous = {"Alice", new Date(0)};
        Object[] current = {"Alice", new Date()};
        PostUpdateEvent event = new PostUpdateEvent(new SampleEntity(), "5", current, previous, null, persister, null);

        auditLogListener.onPostUpdate(event);

        verify(auditLogWriter, never()).submit(any(AuditLog.class));
    }

    @Test
    void onPostUpdateWithNoOldStateIsSkippedRatherThanReportedAsFullChange() {
        EntityPersister persister = persisterWith("name", "phone");
        PostUpdateEvent event = new PostUpdateEvent(new SampleEntity(), "5", new Object[]{"Alice", "123"}, null, null,
                persister, null);

        auditLogListener.onPostUpdate(event);

        verify(auditLogWriter, never()).submit(any(AuditLog.class));
    }

    @Test
    void onPostUpdateSkipsRestrictedEntity() {
        PostUpdateEvent event = new PostUpdateEvent(new Audit(), "1", new Object[]{}, new Object[]{}, null,
                mock(EntityPersister.class), null);

        auditLogListener.onPostUpdate(event);

        verify(auditLogWriter, never()).submit(any(AuditLog.class));
    }

    @Test
    void onPostDeleteSkipsRestrictedEntity() {
        PostDeleteEvent event = new PostDeleteEvent(new Audit(), "1", new Object[]{}, mock(EntityPersister.class), null);

        auditLogListener.onPostDelete(event);

        verify(auditLogWriter, never()).submit(any(AuditLog.class));
    }

    @Test
    void credentialFieldsNeverAppearInDiff() {
        EntityPersister persister = persisterWith("name", "password", "authToken");
        PostInsertEvent event = new PostInsertEvent(new SampleEntity(), "1",
                new Object[]{"Alice", "hash", "jwt"}, persister, null);

        auditLogListener.onPostInsert(event);

        AuditLog saved = captureSaved();
        assertEquals(1, saved.getChanges().size());
        assertNull(saved.getChanges().get("password"));
        assertNull(saved.getChanges().get("authToken"));
    }

    @Test
    void rowsInOneTransactionShareChangesetId() {
        org.springframework.transaction.support.TransactionSynchronizationManager.initSynchronization();
        try {
            EntityPersister persister = persisterWith("name");
            auditLogListener.onPostInsert(new PostInsertEvent(new SampleEntity(), "1", new Object[]{"A"}, persister, null));
            auditLogListener.onPostInsert(new PostInsertEvent(new SampleEntity(), "2", new Object[]{"B"}, persister, null));

            ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
            verify(auditLogWriter, times(2)).submit(captor.capture());
            java.util.UUID first = captor.getAllValues().get(0).getChangesetId();
            org.junit.jupiter.api.Assertions.assertNotNull(first);
            assertEquals(first, captor.getAllValues().get(1).getChangesetId());
        } finally {
            org.springframework.transaction.support.TransactionSynchronizationManager.clearSynchronization();
            AuditChangeset.reset();
        }
    }

    @Test
    void changesetIdNullOutsideTransaction() {
        auditLogListener.onPostInsert(new PostInsertEvent(new SampleEntity(), "1", new Object[]{"A"}, persisterWith("name"), null));

        assertNull(captureSaved().getChangesetId());
    }

    @Test
    void zeroTenantIsStoredAsNull() {
        UserContextDTO userContext = new UserContextDTO();
        userContext.setId(42L);
        userContext.setTenantId(0L);
        UserContextHolder.setUserDto(userContext);

        auditLogListener.onPostInsert(new PostInsertEvent(new SampleEntity(), "1", new Object[]{"Alice"},
                persisterWith("name"), null));

        AuditLog saved = captureSaved();
        assertEquals(42L, saved.getChangedBy());
        assertNull(saved.getTenantId());
    }

    @Test
    void compositeOrNonNumericIdIsSkippedWithoutError() {
        Object compositeId = new Object() {
            @Override
            public String toString() {
                return "SkProgramOrganizerId(skId=1, programId=2)";
            }
        };

        auditLogListener.onPostInsert(new PostInsertEvent(new SampleEntity(), compositeId, new Object[]{"A"},
                persisterWith("name"), null));
        auditLogListener.onPostDelete(new PostDeleteEvent(new SampleEntity(), "not-a-number", new Object[]{"A"},
                persisterWith("name"), null));

        verify(auditLogWriter, never()).submit(any(AuditLog.class));
    }

    @Test
    void numericIdTypesAreAccepted() {
        auditLogListener.onPostInsert(new PostInsertEvent(new SampleEntity(), 15L, new Object[]{"A"},
                persisterWith("name"), null));

        assertEquals(15L, captureSaved().getEntityId());
    }

    @Test
    void onPostDeleteRecordsSnapshot() {
        EntityPersister persister = persisterWith("name", "status");
        Object[] deletedState = {"Alice", "ACTIVE"};
        PostDeleteEvent event = new PostDeleteEvent(new SampleEntity(), "9", deletedState, persister, null);

        auditLogListener.onPostDelete(event);

        AuditLog saved = captureSaved();
        assertEquals("DELETE", saved.getAction());
        assertEquals(9L, saved.getEntityId());
        assertEquals("Alice", saved.getChanges().get("name").get("old"));
        assertNull(saved.getChanges().get("name").get("new"));
        assertEquals(2, saved.getChanges().size());
    }

    @Test
    void attributionStampedFromUserContext() {
        UserContextDTO userContext = new UserContextDTO();
        userContext.setId(42L);
        userContext.setTenantId(7L);
        UserContextHolder.setUserDto(userContext);

        EntityPersister persister = persisterWith("name");
        PostInsertEvent event = new PostInsertEvent(new SampleEntity(), "1", new Object[]{"Alice"}, persister, null);

        auditLogListener.onPostInsert(event);

        AuditLog saved = captureSaved();
        assertEquals(42L, saved.getChangedBy());
        assertEquals(7L, saved.getTenantId());
    }

    @Test
    void attributionNullWhenNoUserContext() {
        EntityPersister persister = persisterWith("name");
        PostInsertEvent event = new PostInsertEvent(new SampleEntity(), "1", new Object[]{"Alice"}, persister, null);

        auditLogListener.onPostInsert(event);

        AuditLog saved = captureSaved();
        assertNull(saved.getChangedBy());
        assertNull(saved.getTenantId());
    }

    @Test
    void writeFailureIsSwallowedNotRethrown() {
        EntityPersister persister = mock(EntityPersister.class);
        doThrow(new RuntimeException("boom")).when(persister).getPropertyNames();
        PostInsertEvent event = new PostInsertEvent(new SampleEntity(), "1", new Object[]{}, persister, null);

        // Must not throw.
        auditLogListener.onPostInsert(event);

        verify(auditLogWriter, never()).submit(any(AuditLog.class));
    }

    @Test
    void onPostInsertResolvesAssociationToIdentifier() {
        Type userType = mock(Type.class);
        when(userType.isEntityType()).thenReturn(true);
        EntityPersister persister = mock(EntityPersister.class);
        when(persister.getPropertyNames()).thenReturn(new String[]{"user"});
        when(persister.getPropertyTypes()).thenReturn(new Type[]{userType});
        // The associated entity's id is resolved from the persistence context.
        // A JDK proxy, not a Mockito mock: ByteBuddy cannot subclass EventSource under Hibernate 6.6.
        EventSource session = (EventSource) java.lang.reflect.Proxy.newProxyInstance(
                EventSource.class.getClassLoader(), new Class<?>[]{EventSource.class},
                (proxy, method, args) -> "getContextEntityIdentifier".equals(method.getName()) ? (Object) 99L : null);
        // The state holds the associated entity instance, not its id.
        PostInsertEvent event = new PostInsertEvent(new SampleEntity(), "1", new Object[]{new SampleEntity()}, persister, session);

        auditLogListener.onPostInsert(event);

        AuditLog saved = captureSaved();
        // Stored as the identifier, never the object graph.
        assertEquals(99L, saved.getChanges().get("user").get("new"));
    }

    @Test
    void onPostInsertSkipsCollectionProperty() {
        Type scalarType = mock(Type.class);
        Type collectionType = mock(Type.class);
        when(collectionType.isCollectionType()).thenReturn(true);
        EntityPersister persister = mock(EntityPersister.class);
        when(persister.getPropertyNames()).thenReturn(new String[]{"name", "roles"});
        when(persister.getPropertyTypes()).thenReturn(new Type[]{scalarType, collectionType});
        PostInsertEvent event = new PostInsertEvent(new SampleEntity(), "1",
                new Object[]{"Alice", new Object()}, persister, null);

        auditLogListener.onPostInsert(event);

        AuditLog saved = captureSaved();
        assertTrue(saved.getChanges().containsKey("name"));
        assertFalse(saved.getChanges().containsKey("roles"));
    }

    @Test
    void requiresPostCommitHandlingIsFalse() {
        assertFalse(auditLogListener.requiresPostCommitHandling(mock(EntityPersister.class)));
    }
}

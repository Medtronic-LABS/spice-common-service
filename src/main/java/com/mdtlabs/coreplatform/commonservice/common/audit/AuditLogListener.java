package com.mdtlabs.coreplatform.commonservice.common.audit;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.AuditLog;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.event.spi.PostDeleteEvent;
import org.hibernate.event.spi.PostDeleteEventListener;
import org.hibernate.event.spi.PostInsertEvent;
import org.hibernate.event.spi.PostInsertEventListener;
import org.hibernate.event.spi.PostUpdateEvent;
import org.hibernate.event.spi.PostUpdateEventListener;
import org.hibernate.persister.entity.EntityPersister;
import org.hibernate.proxy.HibernateProxy;
import org.hibernate.proxy.LazyInitializer;
import org.hibernate.type.Type;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

/**
 * <p>
 * Hibernate post-commit-flush listener that writes one {@link AuditLog} row per
 * entity change (UHIS-1526), with a type-preserving field-level diff. It runs in
 * parallel with the legacy per-column {@link AuditListener} during rollout.
 * </p>
 *
 * <p>Improvements over the legacy listener:</p>
 * <ul>
 *   <li>One row per entity change instead of one per column.</li>
 *   <li>Null transitions captured (value&rarr;null and null&rarr;value).</li>
 *   <li>DELETE actions captured.</li>
 *   <li>{@code changed_by} / {@code tenant_id} attribution from the user context.</li>
 *   <li>High-churn columns filtered via {@link AuditColumnDenylist}.</li>
 *   <li>Write failures surfaced at ERROR. Rows are written after the business transaction
 *       commits (see {@link AuditLogWriter}), so an audit failure can never fail or roll back
 *       the user's save.</li>
 * </ul>
 *
 * @author UHIS-1526
 */
@Configuration
public class AuditLogListener
        implements PostInsertEventListener, PostUpdateEventListener, PostDeleteEventListener {

    private static final String OLD = "old";
    private static final String NEW = "new";

    private static final Set<String> UNSUPPORTED_ID_WARNED = ConcurrentHashMap.newKeySet();

    private static final Set<String> NO_OLD_STATE_WARNED = ConcurrentHashMap.newKeySet();

    private final AuditLogWriter auditLogWriter;

    @Autowired
    public AuditLogListener(AuditLogWriter auditLogWriter) {
        this.auditLogWriter = auditLogWriter;
    }

    @Override
    public void onPostInsert(PostInsertEvent event) {
        if (isRestricted(event.getEntity())) {
            return;
        }
        try {
            Map<String, Map<String, Object>> changes = new LinkedHashMap<>();
            String[] propertyNames = event.getPersister().getPropertyNames();
            Type[] propertyTypes = event.getPersister().getPropertyTypes();
            Object[] state = event.getState();
            SharedSessionContractImplementor session = event.getSession();
            for (int i = 0; i < propertyNames.length; i++) {
                Type type = typeAt(propertyTypes, i);
                if (AuditColumnDenylist.isDenied(propertyNames[i]) || isSkippable(type) || Objects.isNull(state[i])) {
                    continue;
                }
                changes.put(propertyNames[i], diff(null, toStorable(type, state[i], session)));
            }
            // CREATE is a lifecycle event worth recording even when the diff is sparse.
            save(event.getEntity(), event.getId(), Constants.CREATE.toUpperCase(), changes);
        } catch (Exception exception) {
            logFailure(Constants.CREATE, event.getEntity(), event.getId(), exception);
        }
    }

    @Override
    public void onPostUpdate(PostUpdateEvent event) {
        if (isRestricted(event.getEntity())) {
            return;
        }
        try {
            Map<String, Map<String, Object>> changes = new LinkedHashMap<>();
            String[] propertyNames = event.getPersister().getPropertyNames();
            Type[] propertyTypes = event.getPersister().getPropertyTypes();
            Object[] currentState = event.getState();
            Object[] previousState = event.getOldState();
            if (previousState == null) {
                // Without a snapshot (e.g. detached update with select-before-update off) every
                // non-null field would diff against null and read as "everything changed".
                warnNoOldStateOnce(event.getEntity().getClass());
                return;
            }
            SharedSessionContractImplementor session = event.getSession();
            for (int i = 0; i < propertyNames.length; i++) {
                Type type = typeAt(propertyTypes, i);
                if (AuditColumnDenylist.isDenied(propertyNames[i]) || isSkippable(type)) {
                    continue;
                }
                // Resolve associations to their identifiers before comparing so that
                // two proxies for the same row don't register as a spurious change.
                Object previous = toStorable(type, previousState[i], session);
                Object current = toStorable(type, currentState[i], session);
                // deepEquals handles both null transitions (value->null and null->value).
                if (!Objects.deepEquals(previous, current)) {
                    changes.put(propertyNames[i], diff(previous, current));
                }
            }
            if (!changes.isEmpty()) {
                save(event.getEntity(), event.getId(), Constants.UPDATE.toUpperCase(), changes);
            }
        } catch (Exception exception) {
            logFailure(Constants.UPDATE, event.getEntity(), event.getId(), exception);
        }
    }

    @Override
    public void onPostDelete(PostDeleteEvent event) {
        if (isRestricted(event.getEntity())) {
            return;
        }
        try {
            Map<String, Map<String, Object>> changes = new LinkedHashMap<>();
            String[] propertyNames = event.getPersister().getPropertyNames();
            Type[] propertyTypes = event.getPersister().getPropertyTypes();
            Object[] deletedState = event.getDeletedState();
            SharedSessionContractImplementor session = event.getSession();
            if (deletedState != null) {
                for (int i = 0; i < propertyNames.length; i++) {
                    Type type = typeAt(propertyTypes, i);
                    if (AuditColumnDenylist.isDenied(propertyNames[i]) || isSkippable(type) || Objects.isNull(deletedState[i])) {
                        continue;
                    }
                    changes.put(propertyNames[i], diff(toStorable(type, deletedState[i], session), null));
                }
            }
            // DELETE is always recorded, even when the snapshot is empty.
            save(event.getEntity(), event.getId(), Constants.DELETE.toUpperCase(), changes);
        } catch (Exception exception) {
            logFailure(Constants.DELETE, event.getEntity(), event.getId(), exception);
        }
    }

    @Override
    public boolean requiresPostCommitHandling(EntityPersister entityPersister) {
        return false;
    }

    /**
     * Builds and persists a single audit_log row.
     */
    private void save(Object entity, Object id, String action, Map<String, Map<String, Object>> changes) {
        Long entityId = toEntityId(id);
        if (entityId == null) {
            warnUnsupportedIdOnce(entity.getClass());
            return;
        }
        AuditLog auditLog = new AuditLog();
        auditLog.setEntity(entity.getClass().getSimpleName());
        auditLog.setEntityId(entityId);
        auditLog.setAction(action);
        auditLog.setChanges(changes);
        auditLog.setChangesetId(AuditChangeset.currentId());
        UserContextDTO userDto = UserContextHolder.getUserDto();
        if (userDto != null) {
            auditLog.setChangedBy(userDto.getId());
            auditLog.setTenantId(AuditLogWriter.tenantOrNull(userDto.getTenantId()));
        }
        auditLogWriter.submit(auditLog);
    }

    /**
     * @return the id as a {@code Long}, or {@code null} when the entity has a non-numeric or
     * composite key ({@code audit_log.entity_id} is a BIGINT)
     */
    private Long toEntityId(Object id) {
        if (id instanceof Number number) {
            return number.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(id));
        } catch (NumberFormatException _) {
            return null;
        }
    }

    /**
     * Entities with composite or non-numeric keys cannot be recorded; say so once per entity
     * type instead of logging a stack trace on every write.
     */
    private void warnUnsupportedIdOnce(Class<?> entityClass) {
        if (UNSUPPORTED_ID_WARNED.add(entityClass.getName())) {
            Logger.logWarn(String.format("audit_log skips %s: its id is not a single numeric key",
                    entityClass.getSimpleName()));
        }
    }

    /**
     * Updates that arrive without an old-state snapshot are skipped; say so once per entity
     * type rather than on every write.
     */
    private void warnNoOldStateOnce(Class<?> entityClass) {
        if (NO_OLD_STATE_WARNED.add(entityClass.getName())) {
            Logger.logWarn(String.format("audit_log skips UPDATEs of %s: Hibernate supplied no old state",
                    entityClass.getSimpleName()));
        }
    }

    /**
     * @return {@code { "old": <old>, "new": <new> }} for one field. A LinkedHashMap is
     * used because it permits null values (HashMap-style) while keeping key order.
     */
    private Map<String, Object> diff(Object oldValue, Object newValue) {
        Map<String, Object> fieldDiff = new LinkedHashMap<>();
        fieldDiff.put(OLD, oldValue);
        fieldDiff.put(NEW, newValue);
        return fieldDiff;
    }

    private Type typeAt(Type[] types, int index) {
        return (types != null && index < types.length) ? types[index] : null;
    }

    /**
     * Collections and other multi-valued/lazy associations are not recorded in the
     * diff: serializing them can trigger lazy loads or produce unbounded blobs.
     */
    private boolean isSkippable(Type type) {
        return type != null && type.isCollectionType();
    }

    /**
     * Converts a raw property value into something safe and meaningful to store in the
     * JSONB diff. Association values (e.g. {@code @ManyToOne} object references) are
     * reduced to their identifier so we never serialize a whole entity graph — and never
     * trip a {@code LazyInitializationException} that would silently drop the row.
     * Scalars are returned as-is so their JSON type is preserved.
     */
    private Object toStorable(Type type, Object value, SharedSessionContractImplementor session) {
        if (value == null) {
            return null;
        }
        if (type != null && type.isEntityType()) {
            return associationId(value, session);
        }
        return value;
    }

    /**
     * <p>
     * Resolves an associated entity to its identifier, without depending on it being present
     * in the persistence context. Services routinely set relations from a detached stub
     * ({@code country.setId(id)}), which the persistence context knows nothing about; the
     * sources are therefore tried in order:
     * </p>
     * <ol>
     *   <li>a lazy proxy's own identifier, read without forcing initialization;</li>
     *   <li>the persistence context, for managed instances;</li>
     *   <li>the mapping metamodel via {@code PersistenceUnitUtil}, which reads the id straight
     *       off a detached instance.</li>
     * </ol>
     *
     * @return the identifier, or {@code null} when none of the three can supply one. A class
     * name is deliberately never stored: a placeholder is not a value, it loses the real id and
     * it makes every save of the owning entity read as a change (UHIS-1526 follow-up, finding 1).
     */
    private Object associationId(Object value, SharedSessionContractImplementor session) {
        LazyInitializer initializer = HibernateProxy.extractLazyInitializer(value);
        if (initializer != null) {
            // getInternalIdentifier, not getIdentifier: the latter may initialize the proxy.
            Object identifier = initializer.getInternalIdentifier();
            if (identifier != null) {
                return identifier;
            }
        }
        if (session == null) {
            return null;
        }
        Object contextIdentifier = contextIdentifier(value, session);
        return contextIdentifier != null ? contextIdentifier : metamodelIdentifier(value, session);
    }

    /**
     * @return the identifier of a managed instance, or {@code null} when the instance is not in
     * the persistence context (Hibernate returns null there, despite its non-null annotation)
     */
    private Object contextIdentifier(Object value, SharedSessionContractImplementor session) {
        try {
            return session.getContextEntityIdentifier(value);
        } catch (Exception _) {
            return null;
        }
    }

    /**
     * @return the identifier read through the mapping metamodel, or {@code null} when the value is
     * not a mapped entity or has no id set
     */
    private Object metamodelIdentifier(Object value, SharedSessionContractImplementor session) {
        try {
            return session.getFactory().getPersistenceUnitUtil().getIdentifier(value);
        } catch (Exception _) {
            return null;
        }
    }

    private boolean isRestricted(Object entity) {
        return entity == null || entity.getClass().isAnnotationPresent(RestrictAudit.class);
    }

    private void logFailure(String action, Object entity, Object id, Exception exception) {
        String entityName = entity == null ? "unknown" : entity.getClass().getSimpleName();
        Logger.logError(String.format("audit_log write failed for %s %s id=%s", action, entityName, id), exception);
    }
}

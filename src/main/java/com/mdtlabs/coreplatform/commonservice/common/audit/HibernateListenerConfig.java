package com.mdtlabs.coreplatform.commonservice.common.audit;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceUnit;

import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import org.hibernate.event.service.spi.EventListenerRegistry;
import org.hibernate.event.spi.EventType;
import org.hibernate.internal.SessionFactoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


/**
 * <p>
 * This class is responsible for configuring Hibernate event listeners
 * to handle audit-related tasks such as tracking entity insertions and updates.
 * </p>
 *
 * <p>
 * The legacy per-column {@link AuditListener} (writes {@code audit}) is off by default; the new
 * {@link AuditLogListener} (writes {@code audit_log}) is always on. Nothing reads the legacy table.
 * Set {@code audit.legacy-writer.enabled=true} (env {@code AUDIT_LEGACY_WRITER_ENABLED}) to
 * re-enable the legacy writer without a code change or rebuild.
 * </p>
 *
 * @author Tamilarasi Shanmugasundaram
 */
@Component
public class HibernateListenerConfig {
    @PersistenceUnit
    private EntityManagerFactory emf;

    private final AuditListener auditListener;

    private final AuditLogListener auditLogListener;

    @Value("${audit.legacy-writer.enabled:false}")
    private boolean legacyAuditWriterEnabled;


    @Autowired
    public HibernateListenerConfig(AuditListener auditListener, AuditLogListener auditLogListener) {
        this.auditListener = auditListener;
        this.auditLogListener = auditLogListener;
    }

    @PostConstruct
    protected void init() {
        SessionFactoryImpl sessionFactory = emf.unwrap(SessionFactoryImpl.class);
        EventListenerRegistry registry = sessionFactory.getServiceRegistry().getService(EventListenerRegistry.class);
        assert registry != null;
        // Legacy per-column audit -> `audit`. Off by default; enable via audit.legacy-writer.enabled=true.
        if (legacyAuditWriterEnabled) {
            registry.getEventListenerGroup(EventType.POST_INSERT).appendListener(auditListener);
            registry.getEventListenerGroup(EventType.POST_UPDATE).appendListener(auditListener);
        } else {
            Logger.logInfo("Legacy audit writer disabled; writing only to audit_log.");
        }
        // New row-per-entity-change audit -> `audit_log`, incl. deletes.
        registry.getEventListenerGroup(EventType.POST_INSERT).appendListener(auditLogListener);
        registry.getEventListenerGroup(EventType.POST_UPDATE).appendListener(auditLogListener);
        registry.getEventListenerGroup(EventType.POST_DELETE).appendListener(auditLogListener);
    }
}

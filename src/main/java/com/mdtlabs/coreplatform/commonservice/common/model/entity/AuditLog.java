package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mdtlabs.coreplatform.commonservice.common.CustomDateSerializer;
import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;
import com.mdtlabs.coreplatform.commonservice.common.audit.RestrictAudit;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

/**
 * <p>
 * Row-per-entity-change audit record (UHIS-1526). Unlike the legacy {@link Audit}
 * table (one row per changed column), a single {@code AuditLog} row captures one
 * CREATE / UPDATE / DELETE of one entity, with a type-preserving field-level diff
 * held in the {@code changes} JSONB column as
 * {@code { "field": { "old": <value>, "new": <value> } }}.
 * </p>
 *
 * <p>
 * Annotated {@link RestrictAudit} so the audit machinery never audits itself.
 * </p>
 */
@Data
@Entity
@RestrictAudit
@Table(name = TableConstants.TABLE_AUDIT_LOG)
public class AuditLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = FieldConstants.ID)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = FieldConstants.ENTITY, nullable = false)
    private String entity;

    @Column(name = FieldConstants.ENTITY_ID, nullable = false)
    private Long entityId;

    @Column(name = FieldConstants.ACTION, nullable = false)
    private String action;

    @Column(name = FieldConstants.TENANT_ID)
    private Long tenantId;

    /**
     * Acting user id, or {@code null} when there is no user context. A null value is
     * deliberately distinct from the job/system user ids so no-context writes can be
     * bucketed separately.
     */
    @Column(name = FieldConstants.CHANGED_BY)
    private Long changedBy;

    /**
     * Groups every row written in the same transaction (e.g. one "Edit SK" save), see
     * {@code AuditChangeset}. {@code null} when written outside a transaction.
     */
    @Column(name = FieldConstants.CHANGESET_ID)
    private UUID changesetId;

    /**
     * Field-level diff: {@code { "field": { "old": <value>, "new": <value> } }}.
     * LinkedHashMap preserves the entity's property order for readable history.
     */
    @Type(value = JsonBinaryType.class)
    @Column(name = FieldConstants.CHANGES, columnDefinition = "jsonb", nullable = false)
    private Map<String, Map<String, Object>> changes = new LinkedHashMap<>();

    @Column(name = FieldConstants.CHANGED_AT, columnDefinition = "TIMESTAMP", nullable = false, updatable = false)
    @CreationTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    @JsonSerialize(using = CustomDateSerializer.class)
    private Date changedAt;
}

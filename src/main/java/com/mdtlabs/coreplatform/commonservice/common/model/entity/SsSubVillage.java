package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * <p>
 * Junction entity for relationship between SS and sub-villages. Rows are effective-dated
 * (see {@link #effectiveFrom}/{@link #effectiveTo}), not just active/deleted-flagged: a
 * reassignment closes the old row ({@code effectiveTo} set) and opens a new one, so a
 * sub-village's assignment history over time is preserved rather than overwritten in place.
 * Relationship type: One SS → Multiple Sub-Villages (one-to-many)
 * Constraint: One Sub-Village → One currently-open SS assignment (enforced by a partial unique
 * index on {@code effective_to IS NULL}, not at JPA level, so closed historical rows don't
 * conflict with the currently-open one)
 * </p>
 *
 * @author UHIS Team
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = TableConstants.TABLE_SS_SUB_VILLAGE)
@NoArgsConstructor
public class SsSubVillage extends TenantBaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = FieldConstants.SHASTHYA_SHEBIKA_ID, nullable = false)
    private Long shasthyaShebikaId;

    @Column(name = FieldConstants.SUB_VILLAGE_ID, nullable = false)
    private Long subVillageId;

    /**
     * <p>
     * Defaults to "now" so a caller that constructs {@code new SsSubVillage()} without explicitly
     * setting this (this column is {@code NOT NULL}) doesn't hit a constraint violation - Hibernate
     * inserts every mapped column, so a DB-side default alone wouldn't help. Callers that need a
     * specific historical effective date (e.g. an explicitly requested past assignment) should
     * still call {@link #setEffectiveFrom} themselves, which overrides this default.
     * </p>
     */
    @Column(name = FieldConstants.EFFECTIVE_FROM, nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date effectiveFrom = new Date();

    @Column(name = FieldConstants.EFFECTIVE_TO)
    @Temporal(TemporalType.TIMESTAMP)
    private Date effectiveTo;

    @Column(name = FieldConstants.DELETED_AT)
    @Temporal(TemporalType.TIMESTAMP)
    private Date deletedAt;

    // Note: Unique constraint is enforced at database level via a partial unique index,
    // uk_ss_sub_village_unique_open on (sub_village_id) WHERE effective_to IS NULL - replacing the
    // earlier uk_ss_sub_village_unique_active (is_deleted = false AND is_active = true), which
    // migration V2026_09_22_001 drops in favor of this effective-dated version.
}

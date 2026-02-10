package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * <p>
 * Junction entity for relationship between SS and sub-villages.
 * Relationship type: One SS → Multiple Sub-Villages (one-to-many)
 * Constraint: One Sub-Village → One SS (one-to-one, enforced by database unique index)
 * 
 * Note: The unique constraint is enforced at database level via partial unique index,
 * not at JPA level, to allow soft-deleted records while maintaining uniqueness for active records.
 * </p>
 *
 * @author UHIS Team
 */
@Data
@Entity
@Table(name = TableConstants.TABLE_SS_SUB_VILLAGE)
@NoArgsConstructor
public class SsSubVillage extends TenantBaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = FieldConstants.SHASTHYA_SHEBIKA_ID, nullable = false)
    private Long shasthyaShebikaId;

    @Column(name = FieldConstants.SUB_VILLAGE_ID, nullable = false)
    private Long subVillageId;
    
    // Note: Unique constraint is enforced at database level via partial unique index
    // uk_ss_sub_village_unique_active on (sub_village_id) WHERE is_deleted = false AND is_active = true
}


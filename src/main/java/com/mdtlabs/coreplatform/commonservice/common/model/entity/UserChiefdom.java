package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * Junction entity for Area Manager–Upazila assignment. AM is linked to multiple upazilas (chiefdoms),
 * which can be from multiple districts. Unique (userId, chiefdomId) enforced at database level.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableConstants.TABLE_USER_CHIEFDOM)
@NoArgsConstructor
public class UserChiefdom extends TenantBaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = FieldConstants.USER_ID, nullable = false)
    private Long userId;

    @Column(name = FieldConstants.CHIEFDOM_ID, nullable = false)
    private Long chiefdomId;
}

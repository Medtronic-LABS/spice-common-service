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
 * Junction entity for user–division assignment.
 * Unique (userId, divisionId) enforced at database level.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableConstants.TABLE_USER_DIVISION)
@NoArgsConstructor
public class UserDivision extends TenantBaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = FieldConstants.USER_ID, nullable = false)
    private Long userId;

    @Column(name = FieldConstants.DIVISION_ID, nullable = false)
    private Long divisionId;
}

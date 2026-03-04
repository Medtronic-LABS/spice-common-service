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
 * Branch entity for reporting hierarchy (UC-11 Manage Branches).
 * Links to District and Chiefdom (Upazila). Division is a future activity; no division_id in current scope.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableConstants.TABLE_BRANCH)
@NoArgsConstructor
public class Branch extends TenantBaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = FieldConstants.NAME, nullable = false)
    private String name;

    @Column(name = FieldConstants.CODE, nullable = false)
    private String code;

    @Column(name = FieldConstants.CURRENT_ACCOUNT_CODE, nullable = false)
    private String currentAccountCode;

    @Column(name = FieldConstants.DISTRICT_ID, nullable = false)
    private Long districtId;

    @Column(name = FieldConstants.CHIEFDOM_ID)
    private Long chiefdomId;

    @Column(name = FieldConstants.SK_POSITION_COUNT)
    private Integer skPositionCount = 0;

    @Column(name = FieldConstants.SS_POSITION_COUNT)
    private Integer ssPositionCount = 0;

    @Column(name = FieldConstants.PO_POSITION_COUNT)
    private Integer poPositionCount = 0;

    @Column(name = FieldConstants.FO_POSITION_COUNT)
    private Integer foPositionCount = 0;
}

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
 * <p>
 * ShasthyaShebika entity represents a community health volunteer (SS) 
 * assigned to a Shastiya Kormi (SK) user. SS are NOT system users.
 * </p>
 *
 * @author UHIS Team
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = TableConstants.TABLE_SHASTHYA_SHEBIKA)
@NoArgsConstructor
public class ShasthyaShebika extends TenantBaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = FieldConstants.NAME, nullable = false)
    private String name;

    @Column(name = FieldConstants.PHONE_NUMBER)
    private String phoneNumber;

    @Column(name = FieldConstants.SS_ID, nullable = false)
    private String ssId;  // SS01, SS02, etc.

    @Column(name = FieldConstants.SHASTHYA_KORMI_ID, nullable = false)
    private Long shasthyaKormiId;  // FK to user(id)
}


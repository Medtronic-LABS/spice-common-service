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
 * The Sub county class represents a subCounty entity with properties such as name, code, country, and
 * county.
 * </p>
 */
@Entity
@Table(name = TableConstants.TABLE_SUB_COUNTY)
@Data
@NoArgsConstructor
public class SubCounty extends TenantBaseEntity {

    @Column(name = FieldConstants.NAME)
    private String name;

    @Column(name = FieldConstants.CODE)
    private String code;

    @Column(name = FieldConstants.COUNTRY_ID)
    private Long countryId;

    @Column(name = FieldConstants.COUNTY_ID)
    private Long countyId;

    public SubCounty(String name) {
        this.name = name;
    }

    public SubCounty(String name, String code, Long countryId, Long countyId, Long tenantId) {
        this.name = name;
        this.code = code;
        this.countryId = countryId;
        this.countyId = countyId;
        this.tenantId = tenantId;
    }
}

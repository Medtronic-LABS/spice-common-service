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
 * The Village class represents a village entity with various attributes such as name, code, and
 * associations with other entities like Country, County, SubCounty, and HealthFacility.
 * </p>
 */
@Entity
@Data
@Table(name = TableConstants.TABLE_VILLAGE)
@NoArgsConstructor
public class Village extends BaseEntity {

    @Column(name = FieldConstants.NAME)
    private String name;

    @Column(name = FieldConstants.CODE)
    private String code;

    @Column(name = FieldConstants.TYPE)
    private String type;
    
    @Column(name = FieldConstants.COUNTRY_ID)
    private Long countryId;

    @Column(name = FieldConstants.COUNTY_ID)
    private Long countyId;

    @Column(name = FieldConstants.SUB_COUNTY_ID)
    private Long subCountyId;

	public Village(String name, String code, String type, Long countryId, Long countyId, Long subCountyId) {
		this.name = name;
		this.code = code;
		this.type = type;
		this.countryId = countryId;
		this.countyId = countyId;
		this.subCountyId = subCountyId;
	}
}

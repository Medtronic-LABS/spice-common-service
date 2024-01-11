package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = TableConstants.TABLE_COUNTRY)
public class Country extends TenantBaseEntity {
	
    @Column(name = FieldConstants.NAME)
	private String name;

    @Column(name = FieldConstants.COUNTRY_CODE)
	private String countryCode;

    @Column(name = FieldConstants.UNIT_MEASUREMENT)
	private String unitMeasurement;
    
}

package com.mdtlabs.coreplatform.common.model.entity;

import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotEmpty;

/**
 * <p>
 * This class is an entity class for country table.
 * </p>
 * 
 * @author VigneshKumar created on Jun 2022
 */
@Data
@Entity
@Table(name = TableConstants.TABLE_COUNTRY)
public class Country extends TenantBaseEntity {

	private static final long serialVersionUID = 1L;

	@NotEmpty(message = ErrorConstants.COUNTRY_NAME_NOT_NULL)
	@Column(name = FieldConstants.NAME)
	private String name;

	@NotEmpty(message = ErrorConstants.COUNTRYCODE_NOT_NULL)
	@Column(name = FieldConstants.COUNTRY_CODE)
	private String countryCode;

	@NotEmpty(message = ErrorConstants.UNIT_MEASUREMENT_NOT_NULL)
	@Column(name = FieldConstants.UNIT_MEASUREMENT)
	private String unitMeasurement;

	@Column(name = FieldConstants.IS_QUALIPHARM_ENABLED)
	private Boolean isQualipharmEnabled;

	@Column(name = FieldConstants.IS_OFFLINE_ENABLED)
	private Boolean isOfflineEnabled;	

	public Country(Long countryId) {
		super(countryId);
	}

	public Country() {}
}

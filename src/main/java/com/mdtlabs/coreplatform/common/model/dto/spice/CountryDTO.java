package com.mdtlabs.coreplatform.common.model.dto.spice;

import javax.validation.constraints.NotEmpty;

import com.mdtlabs.coreplatform.common.ErrorConstants;

import lombok.Data;

/**
 * This is an DTO class for Country entity.
 * 
 * @author Niraimathi S
 *
 */
@Data
public class CountryDTO {
	private Long id;
	
	@NotEmpty(message = ErrorConstants.COUNTRY_NAME_NOT_NULL)
	private String name;

	@NotEmpty(message = ErrorConstants.COUNTRYCODE_NOT_NULL)
	private String countryCode;

	@NotEmpty(message = ErrorConstants.UNIT_MEASUREMENT_NOT_NULL)
	private String unitMeasurement;

	private Boolean isOfflineEnabled;
    
    private Long tenantId;

}

package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;
import javax.validation.constraints.NotEmpty;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;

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
    
    private Long tenantId;

}

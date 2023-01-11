package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

import com.mdtlabs.coreplatform.common.ErrorConstants;

import lombok.Data;

/**
 * This is an DTO class for Country entity.
 * 
 * @author Niraimathi S
 *
 */
@Data
public class CountryOrganizationDTO {
    private long id;

//	private boolean isDeleted;
//
//	private boolean isActive;

    @NotEmpty(message = ErrorConstants.COUNTRY_NAME_NOT_NULL)
    private String name;

    @NotEmpty(message = ErrorConstants.COUNTRYCODE_NOT_NULL)
    private String countryCode;

    @NotEmpty(message = ErrorConstants.UNIT_MEASUREMENT_NOT_NULL)
    private String unitMeasurement;

    @Size(min = 1, message = ErrorConstants.USER_MIN_SIZE)
    @Valid
    private List<UserOrganizationDTO> users;

    private Long tenantId;
}

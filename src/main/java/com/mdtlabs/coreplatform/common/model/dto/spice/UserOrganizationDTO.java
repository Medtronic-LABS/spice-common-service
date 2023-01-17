package com.mdtlabs.coreplatform.common.model.dto.spice;

import javax.validation.constraints.NotEmpty;

import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Timezone;

import lombok.Data;

@Data
public class UserOrganizationDTO {
    private long id;

    @NotEmpty(message = ErrorConstants.EMAIL_NOT_NULL)
    private String username;

    @NotEmpty(message = ErrorConstants.LAST_NAME_NOT_NULL)
    private String firstName;

    @NotEmpty(message = ErrorConstants.FIRST_NAME_NOT_NULL)
    private String lastName;

    private String gender;

    private Country country;

    private String countryCode;

    @NotEmpty(message = ErrorConstants.PHONE_NUMBER_NOT_NULL)
    private String phoneNumber;

    private Timezone timezone;
}

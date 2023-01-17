package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.model.entity.Account;

import lombok.Data;

@Data
public class OperatingUnitOrganizationDTO {
    @NotBlank(message = ErrorConstants.ACCOUNT_NAME_NOT_NULL)
    private String name;

    private Account account;

    private Long countryId;

    private Long tenantId;

    private Long parentOrganizationId;

    @Size(min = 1, message = ErrorConstants.USER_MIN_SIZE)
    @Valid
    private List<UserOrganizationDTO> users;
}

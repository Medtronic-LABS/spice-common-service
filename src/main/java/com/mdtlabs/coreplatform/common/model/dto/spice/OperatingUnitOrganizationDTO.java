package com.mdtlabs.coreplatform.common.model.dto.spice;

import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;

@Data
public class OperatingUnitOrganizationDTO {
    @NotBlank(message = ErrorConstants.ACCOUNT_NAME_NOT_NULL)
    private String name;

    private Account account;

    private Long countryId;

    private Long tenantId;

    private Long parentOrganizationId;

    @Size(min = 1, message = ErrorConstants.OU_USER_MIN_SIZE)
    @Valid
    private List<UserOrganizationDTO> users;
}

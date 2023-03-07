package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

import javax.validation.constraints.NotNull;

import com.mdtlabs.coreplatform.common.ErrorConstants;

import lombok.Data;

@Data
public class AccountDetailsWorkflowDTO {
    
    private Long id;

	private Long tenantId;

	private String name;

    @NotNull(message = ErrorConstants.ACCOUNT_WORKFLOW_VIEWSCREEN_NOT_NULL)
    private List<String> viewScreens;

    private String workflow;

    private String moduleType;

    @NotNull(message = ErrorConstants.COUNTRY_ID_NOT_NULL)
    private Long countryId;

    private boolean isDefault;

    private Long tenantId;
}

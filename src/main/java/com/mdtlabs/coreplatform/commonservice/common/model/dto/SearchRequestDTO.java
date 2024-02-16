package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.List;

import lombok.Data;

@Data
public class SearchRequestDTO extends PaginateDTO {

	private Long id;

	private String name;

	private Long countryId;

	private Long healthFacilityId;
	
	private Long tenantId;

    private String userType;

	private boolean isUserBased;

	private boolean isAdmin;

	private String email;

	private Long healthFacilityTenantId;

	private Long chifedomTenantId;

	private List<Long> tenantIds;

	private List<Long> ids;

	private List<String> metaNames;
}

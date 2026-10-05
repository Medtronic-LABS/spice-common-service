package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.List;
import java.util.Set;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class SearchRequestDTO extends PaginateDTO {

	private Long id;

	private String name;

	private Long countryId;

	private String countryCode;

	private Long healthFacilityId;
	
	private Long tenantId;

    private String userType;

	private boolean isUserBased;

	private boolean isViewed;

	private boolean isAdmin;

	private String email;

	private Long healthFacilityTenantId;

	private Long chiefdomTenantId;

	private List<Long> tenantIds;

	private Set<Long> userIds;

	private Set<Long> villageIds;

	private Set<String> fhirIds;

	private List<Long> ids;

	private List<String> metaNames;

	private List<Long> workflowIds;

	private boolean isTenantBased;

	private String phoneNumber;

	private Long districtId;

	private Long divisionId;

	private Long userId;

	private String newPassword;

	private String oldPassword;

	private String username;

	private String summary;

	private List<Long> healthFacilityLinkedVillages;

	private List<Long> linkedVillageIds;

	private Long count;

	private List<String> appTypes;

	public SearchRequestDTO() {}

	public SearchRequestDTO(Long id) {
		this.id = id;
	}

	public SearchRequestDTO(Long id, Long count) {
        this.id = id;
		this.count = count;
    }

	public SearchRequestDTO(String name, Long countryId) {
		this.name = name;
		this.countryId = countryId;
	}

	public SearchRequestDTO(Long tenantIdId, String month, String year, Boolean isDHISStatusNeeded) {
		this.tenantId = tenantIdId;
		this.month = month;
		this.year = year;
		this.isDHISStatusNeeded = isDHISStatusNeeded;
	}

	private String roleType;

	private List<String> roleNames;

	private Boolean isSiteUsers;

	private Boolean isFacilityUsersOnly;

	private Long parentRegionId;

    private boolean isNonNcdWorkflowEnabled;

	private Long cultureId;

	private String formName;

	private Long parentOrganizationId;

	private Long ignoreTenantId;

	private String roleName;

	private Boolean isTermsAndConditionsAccepted;

	private List<Long> classificationIds;

	private List<Long> brandIds;

	private List<Long> dosageFormIds;

	private List<String> healthFacilityTypes;

	private List<Long> divisionIds;

	private List<Long> districtIds;

	private List<Long> chiefdomIds;
	
	private Boolean isDHISStatusNeeded;

	private String month;

	private String year;

	private String groupName;

	private boolean isHf4User;

	private boolean isIncludesDisabled;
}

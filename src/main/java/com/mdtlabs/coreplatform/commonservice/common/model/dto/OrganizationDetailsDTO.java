package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;


/**
 * This is DTO class to get organization.
 */
@Data
public class OrganizationDetailsDTO {

    private Long userId;

    private String formName;

    private Long chiefdomDistrictId;

    private String chiefdomDistrictName;

    private Long chiefdomDistrictTenantId;

    private Long chiefdomDistrictParentOrgId;

    private Long healthFacilityDistrictId;

    private String healthFacilityDistrictName;

    private Long healthFacilityDistrictTenantId;

    private Long healthFacilityDistrictParentOrgId;

    private Long healthFacilityChiefdomId;

    private String healthFacilityChiefdomName;

    private Long healthFacilityChiefdomTenantId;

    private Long healthFacilityChiefdomParentOrgId;

    public OrganizationDetailsDTO(Long userId, String formName, Long chiefdomDistrictId, String chiefdomDistrictName, Long chiefdomDistrictTenantId, Long chiefdomDistrictParentOrgId,
                                  Long healthFacilityDistrictId, String healthFacilityDistrictName, Long healthFacilityDistrictTenantId, Long healthFacilityDistrictParentOrgId,
                                  Long healthFacilityChiefdomId, String healthFacilityChiefdomName, Long healthFacilityChiefdomTenantId, Long healthFacilityChiefdomParentOrgId) {
        this.userId = userId;
        this.formName = formName;
        this.chiefdomDistrictId = chiefdomDistrictId;
        this.chiefdomDistrictName = chiefdomDistrictName;
        this.chiefdomDistrictTenantId = chiefdomDistrictTenantId;
        this.chiefdomDistrictParentOrgId = chiefdomDistrictParentOrgId;
        this.healthFacilityDistrictId = healthFacilityDistrictId;
        this.healthFacilityDistrictName = healthFacilityDistrictName;
        this.healthFacilityDistrictTenantId = healthFacilityDistrictTenantId;
        this.healthFacilityDistrictParentOrgId = healthFacilityDistrictParentOrgId;
        this.healthFacilityChiefdomId = healthFacilityChiefdomId;
        this.healthFacilityChiefdomName = healthFacilityChiefdomName;
        this.healthFacilityChiefdomTenantId = healthFacilityChiefdomTenantId;
        this.healthFacilityChiefdomParentOrgId = healthFacilityChiefdomParentOrgId;
    }
}

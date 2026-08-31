package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Culture;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Designation;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Timezone;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Village;

@Data
public class UserRequestDTO {

    private Long id;

    @JsonAlias("first_name")
    private String firstName;

    @JsonAlias("middle_name")
    private String middleName;

    @JsonAlias("last_name")
    private String lastName;

    @JsonAlias("gender")
    private String gender;

    @JsonAlias("phone_number")
    private String phoneNumber;

    @JsonAlias("user_name")
    private String username;

    @JsonAlias("email")
    private String email;

    @JsonAlias("country_code")
    private String countryCode;

    @JsonAlias("role_ids")
    private List<Long> roleIds;

    @JsonAlias("role_names")
    private List<String> roleNames;

    @JsonAlias("fhir_id")
    private String fhirId;

    @JsonAlias("tenant_id")
    private Long tenantId;

    @JsonAlias("village_ids")
    private List<Long> villageIds;

    @JsonAlias("district_ids")
    private List<Long> districtIds;

    @JsonAlias("chiefdom_ids")
    private List<Long> chiefdomIds;

    @JsonAlias("division_ids")
    private List<Long> divisionIds;

    @JsonAlias("villages")
    private List<Village> villages;

    @JsonAlias("country")
    private Country country;

    @JsonAlias("timezone")
    private Timezone timezone;

    @JsonAlias("supervisor_id")
    private Long supervisorId;

    @JsonAlias("program_organizer_id")
    private Long programOrganizerId;

    @JsonAlias("insight_user_organization_ids")
    private List<Long> insightUserOrganizationIds;

    @JsonAlias("report_user_organization_ids")
    private List<Long> reportUserOrganizationIds;

    @JsonAlias("insight_user_organization")
    private List<Organization> insightUserOrganization;

    @JsonAlias("report_user_organization")
    private List<Organization> reportUserOrganization;

    @JsonAlias("community_unit_id")
    private Long communityUnitId;

    @JsonAlias("culture")
    private Culture culture;

    @JsonAlias("designation")
    private Designation designation;

    @JsonAlias("app_types")
    private List<String> appTypes;

    @JsonAlias("reassign_user_list")
    private List<Map<String,Long>> reassignUserList = new ArrayList<>();

    @JsonAlias("deactivate_user_id")
    private Long deactivateUserId;

    @JsonAlias("health_facility_id")
    private Long healthFacilityId;

    @JsonAlias("branch_ids")
    private List<Long> branchIds;

}

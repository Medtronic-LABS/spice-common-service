package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.ArrayList;
import java.util.Date;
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

    /**
     * The Shasthya Kormi users tagged to this Program Organizer. PO-centric: SK-to-PO mapping is
     * managed from the PO form only, which is why the former {@code programOrganizerId} field on
     * the SK side no longer exists.
     *
     * <p>
     * Always sent by the frontend - an empty list when no SKs are tagged, never omitted. On update
     * an empty list explicitly clears the PO's team; an absent (null) list is rejected rather than
     * coerced, so a client that does not know about this field cannot silently wipe a mapping.
     * </p>
     */
    @JsonAlias("sk_ids")
    private List<Long> skIds;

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

    /**
     * <p>
     * Defaults to {@code TRUE}, not {@code null}: {@code User.isActive} is a primitive
     * {@code boolean}, and ModelMapper writes a null {@code Boolean} source straight through as
     * {@code false} rather than leaving the destination at its own default - confirmed against
     * modelmapper 3.2.0. A request that omits this field must still create/update an active user,
     * so the DTO's own default has to be non-null. Callers that go through
     * {@code OrganizationServiceImpl.mapUser} are unaffected either way (it already reads this
     * field with an explicit null-safe check), but {@code createSuperAdmin}/{@code
     * updateSuperAdmin} map straight through ModelMapper and would otherwise silently deactivate
     * the user on any request that doesn't set {@code isActive} explicitly.
     * </p>
     */
    @JsonAlias("is_active")
    private Boolean isActive = Boolean.TRUE;

    /**
     * <p>
     * Expected as ISO-8601 with an explicit offset (or epoch millis) - a date-only value like
     * {@code "2026-01-01"} is parsed as UTC midnight by Jackson, which is 06:00 in Bangladesh.
     * </p>
     */
    @JsonAlias("effective_from")
    private Date effectiveFrom;

}

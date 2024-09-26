package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import org.modelmapper.ModelMapper;

import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.CountryRole;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;

/**
 * This a DTO class for User entity for response.
 * 
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponseDTO {
    
    private Long id;

    private String firstName;

    private Set<Role> roles = new HashSet<>();

    private String middleName;

    private String lastName;

    private String gender;

    private String phoneNumber;

    private String username;

    private String countryCode;

    private Country country;

    private Set<Organization> organizations;

	private Long tenantId;

    private String fhirId;

	private List<String> suiteAccess;

    private UserResponseDTO supervisor;

    private List<VillageDTO> villages;

    private Set<Long> healthFacilityIds;

    private List<OrganizationDTO> supersetUserOrganization;

    private Integer supersetId;

    public List<RoleResponseDTO> getRoles() {
        ModelMapper mapper = new ModelMapper();
        if (Objects.isNull(roles)) {
            return new ArrayList<>();
        }
		return roles.stream().map(role -> mapper.map(role, RoleResponseDTO.class)).toList();
	}

    public List<OrganizationDTO> getOrganizations() {
        ModelMapper mapper = new ModelMapper();
        if (Objects.isNull(this.organizations)) {
            return new ArrayList<>();
        }
        return organizations.stream().map(org ->mapper.map(org, OrganizationDTO.class)).toList();
    }

    public CountryDTO getCountry() {
        if (!Objects.isNull(this.country)) {
            return new ModelMapper().map(this.country, CountryDTO.class);
        }
        return null;
    }

    public List<OrganizationDTO> getSupersetUserOrganization() {
        ModelMapper mapper = new ModelMapper();
        if (Objects.isNull(this.supersetUserOrganization)) {
            return new ArrayList<>();
        }
        return supersetUserOrganization.stream().map(org ->mapper.map(org, OrganizationDTO.class)).toList();
    }

}

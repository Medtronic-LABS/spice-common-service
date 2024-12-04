package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Designation;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Timezone;

import lombok.Data;

@Data
public class AuthUserDTO {

    private long id;

    private String firstName;

    private String lastName;

    private String username;

    private String phoneNumber;

    private Set<Role> roles = new HashSet<>();

    private boolean active;

    private String authorization;

    private long currentDate;

    private Set<Organization> organizations;

    private Set<Organization> reportUserOrganization;

    private Set<Organization> insightUserOrganization;

    private long tenantId;

    private String countryCode;

    private Country country;

    private Boolean isSuperUser = false;

    private Boolean isJobUser = false;

    private Set<String> suiteAccess = new HashSet<>();

    private String client;

    private String fhirId;

    private Timezone timezone;

    private CultureDTO culture;

    private Boolean isTermsAndConditionsAccepted;
    
    private Designation designation;

    public Set<RoleDTO> getRoles() {
        return roles.stream().map(role -> new ModelMapper().map(role, RoleDTO.class)).collect(Collectors.toSet());
    }

    public CountryDTO getCountry() {
        if (Objects.isNull(country)) {
            return null;
        }
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(country, CountryDTO.class);
    }

    public Set<AuthOrganizationDTO> getOrganizations() {
        if (!Objects.isNull(this.organizations)) {
            return this.organizations.stream()
                    .map(org -> new ModelMapper().map(org, AuthOrganizationDTO.class))
                    .collect(Collectors.toSet());
        }
        return new HashSet<>();
    }


    public CommonResponseDTO getDesignation() {
        ModelMapper modelMapper = new ModelMapper();
        if (Objects.isNull(designation)) {
            return new CommonResponseDTO();
        }
        return modelMapper.map(designation, CommonResponseDTO.class);
    }
}

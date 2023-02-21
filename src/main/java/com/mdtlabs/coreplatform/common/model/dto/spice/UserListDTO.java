package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.mdtlabs.coreplatform.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.common.model.dto.TimezoneDTO;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.Timezone;

import lombok.Data;

/**
 * <p>
 * This is a DTO class for user entity.
 * </p>
 *
 * @author Vigneshkumar Created on 30 Jun 2022
 */
@Data
@JsonInclude(Include.NON_NULL)
public class UserListDTO {
    
    private long id;

    private String username;

    private String gender;

    private Set<Role> roles = new HashSet<>();

    private boolean active; 

    private String firstName;

    private String lastName;

    private String middleName;

    private String phoneNumber;

    private Country country;

    private Timezone timezone;

    private Set<Organization> organizations;
    
    private Boolean isBlocked;

    private String countryCode;

    private Long deviceInfoId;
    
    private long tenantId;
    
    private Boolean isSuperUser = false;
    
    private String defaultOrganizationName;

    public TimezoneDTO getTimezone() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(timezone, TimezoneDTO.class);
    }
    
    public Set<RoleDTO> getRoles() {
        return roles.stream().map(role -> new ModelMapper().map(role, RoleDTO.class)).collect(Collectors.toSet());
    }

    public CountryDTO getCountry() {
        ModelMapper modelMapper = new ModelMapper();
        if (Objects.isNull(country)) {
            return null;
        }
        return modelMapper.map(country, CountryDTO.class);
    }

    public String getDefaultOrganizationName() {
        Organization organization = organizations.stream().filter(org -> Objects.equals(org.getId(), this.tenantId))
            .findFirst().orElse(null);
        defaultOrganizationName = !Objects.isNull(organization) ? organization.getName() : null;
        return defaultOrganizationName;
    }
}

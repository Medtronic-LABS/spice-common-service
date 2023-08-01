package com.mdtlabs.coreplatform.common.model.dto;

import com.mdtlabs.coreplatform.common.model.dto.spice.CountryDTO;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.Timezone;
import lombok.Data;
import org.modelmapper.ModelMapper;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * This is a DTO class for user entity.
 * 
 * @author Vigneshkumar Created on 30 Jun 2022
 */
@Data
public class AuthUserDTO {

    private long id;

    private String username;

    private String gender;

    private Set<Role> roles = new HashSet<>();

    private boolean active;

    private boolean accountExpired;

    private boolean accountLocked;

    private boolean credentialsExpired;

    private String authorization;

    private long currentDate;

    private String firstName;

    private String lastName;

    private String middleName;

    private String subject;

    private String phoneNumber;

    private Timezone timezone;

    private Set<Organization> organizations;

    private long tenantId;

    private String countryCode;

    private Boolean isBlocked;

    private Country country;

    private Long deviceInfoId;

    private Boolean isSuperUser = false;
    
    private Long cultureId;
    
    private Long siteId;
    
    private String siteName;

    public Set<RoleDTO> getRoles() {
        return roles.stream().map(role -> new ModelMapper().map(role, RoleDTO.class)).collect(Collectors.toSet());
    }

    public TimezoneDTO getTimezone() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(timezone, TimezoneDTO.class);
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
            return this.organizations.stream().map(org -> new ModelMapper().map(org, AuthOrganizationDTO.class)).collect(Collectors.toSet());
        }
        return new HashSet<>();
    }
}

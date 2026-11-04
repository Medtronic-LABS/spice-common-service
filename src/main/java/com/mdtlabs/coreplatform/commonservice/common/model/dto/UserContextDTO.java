package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.List;

import org.modelmapper.ModelMapper;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Timezone;

import lombok.Data;

@Data
public class UserContextDTO {

    private Long id;

    private String firstName;

    private String lastName;

    private String username;

    private String email;

    private String phoneNumber;

    private List<Role> roles = new ArrayList<>();

    private boolean active;

    private String authorization;

    private String cookie;

    private long currentDate;

    private long tenantId;

    private String countryCode;

    private Country country;

    private Boolean isSuperUser = false;

    private Boolean isJobUser = false;

    private Set<Long> organizationIds;

    private Set<String> suiteAccess = new HashSet<>();

    private String client;

    private String fhirId;

    private String districtCode;

    private Timezone timezone;

    private Long cultureId;

    private CultureDTO culture;

    private Boolean isTermsAndConditionsAccepted;

    /**
     * The user's current remote resync request (token, scope, frozen), set at login from the active
     * user_resync_request row; null when the user has never had one.
     */
    private ResyncDetailsDTO resyncDetails;

    public TimezoneDTO getTimezone() {
        ModelMapper modelMapper = new ModelMapper();
        if (Objects.isNull(timezone)) {
            return null;
        }
        return modelMapper.map(timezone, TimezoneDTO.class);
    }

    public List<RoleDTO> getRoles() {
        if (Objects.isNull(roles)) {
            return new ArrayList<>();
        }
        return roles.stream().map(role -> {
            RoleDTO dto = new ModelMapper().map(role, RoleDTO.class);
            dto.setName(role.getName());
            return dto;
        }).toList();
    }

    public CountryDTO getCountry() {
        ModelMapper modelMapper = new ModelMapper();
        if (Objects.isNull(country)) {
            return null;
        }
        return modelMapper.map(country, CountryDTO.class);
    }
}

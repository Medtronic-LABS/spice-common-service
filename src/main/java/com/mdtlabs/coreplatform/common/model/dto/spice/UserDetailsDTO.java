package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import javax.validation.constraints.NotEmpty;

import org.modelmapper.ModelMapper;

import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.model.dto.TimezoneDTO;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.Timezone;

import lombok.Data;

@Data
public class UserDetailsDTO {
    
    private long id;

    @NotEmpty(message = ErrorConstants.EMAIL_NOT_NULL)
    private String username;

    @NotEmpty(message = ErrorConstants.LAST_NAME_NOT_NULL)
    private String firstName;

    @NotEmpty(message = ErrorConstants.FIRST_NAME_NOT_NULL)
    private String lastName;

    private String gender;

    private Country country;

    private String countryCode;

    @NotEmpty(message = ErrorConstants.PHONE_NUMBER_NOT_NULL)
    private String phoneNumber;

    private Set<Role> roles = new HashSet<>();
    
    private Timezone timezone;
    
    private Long tenantId;
    
    private Long cultureId;

    private String village;
    
    private String catchmentArea;
    
    private String communityUnion;

    public TimezoneDTO getTimezone() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(timezone, TimezoneDTO.class);
    }

    public CountryDTO getCountry() {
        ModelMapper modelMapper = new ModelMapper();
        if (Objects.isNull(country)) {
            return null;
        }
        return modelMapper.map(country, CountryDTO.class);
    }
}

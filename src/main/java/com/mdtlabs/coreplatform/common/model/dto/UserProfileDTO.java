package com.mdtlabs.coreplatform.common.model.dto;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;

import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.Timezone;

import lombok.Data;

/**
 * This is a DTO class for user profile entity.
 *
 * @author TamilarasiShanmugasundaram created on July 26, 2022
 */
@Data
public class UserProfileDTO {

	private long id;

	private Set<Role> roles = new HashSet<>();

	private String firstName;

	private String lastName;
	
	private String username;
	
	public Set<RoleDTO> getRoles() {
		return roles.stream().map(role -> new ModelMapper().map(role, RoleDTO.class)).collect(Collectors.toSet());
	}

	private Set<Organization> organizations;

	private Long tenantId;
	
	private Timezone timezone;
	
	private String phoneNumber;
	
	private String gender;
	
    private String countryCode;
    
    private Country country;
	
    public TimezoneDTO getTimezone() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(timezone, TimezoneDTO.class);
    }
}

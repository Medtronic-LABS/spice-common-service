package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;

import lombok.Data;

@Data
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

	private Set<SuiteAccessDTO> application;

    private UserResponseDTO supervisor;

    public Set<RoleDTO> getRoles() {
		return roles.stream().map(role -> new ModelMapper().map(role, RoleDTO.class)).collect(Collectors.toSet());
	}

}

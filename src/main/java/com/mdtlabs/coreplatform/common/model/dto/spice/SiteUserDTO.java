package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Set;

import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.Timezone;

import lombok.Data;

@Data
public class SiteUserDTO {

    private Long id;
    
    private String firstName;
    
    private String lastName;
    
    private String username;
    
    private String phoneNumber;
    
    private String gender;
    
    private Country country;
    
    private Timezone timezone;
    
    private String countryCode;
    
    private Set<Role> roles;
    
    private boolean isRedRisk;
    
    private Long tenantId;
}

package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.CountryRole;

import lombok.Data;

/**
 * This is DTO class for  role response.
 * 
 * @author Karthick M created on May 29 2024.
 */
@Data
public class RoleResponseDTO {

    private Long id;

    private String name;
    
    private Long level;

    private String groupName;  

    private String displayName;

	private String suiteAccessName;
    
    @JsonIgnore
    private List<CountryRole> countryRoles;

    public String getDisplayName() {
        if (!Objects.isNull(UserContextHolder.getUserDto()) && !Objects.isNull(this.countryRoles) && !this.countryRoles.isEmpty()) {
            return this.countryRoles.stream().filter(countryRole -> countryRole.getCountryId().equals(UserContextHolder.getUserDto().getCountry().getId())).findFirst().orElse(new CountryRole()).getDisplayName();
        }
        return this.displayName;
    }

    

}

package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import jakarta.persistence.Transient;
import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class RoleDTO {

    private Long id;

    private String name;
	
    private Long level;

    private String suiteAccessName;

    /** UHIS-3593: see {@link com.mdtlabs.coreplatform.commonservice.common.model.entity.Role#getGeoScopeLevel()}. */
    private String geoScopeLevel;

    private boolean chiefdomScoped;

    private boolean nonCommunity;

    private boolean telecounselor;

    private boolean teleSupport;

    private boolean hierarchyVisibilityScoped;

    private List<String> appTypes;

    private Set<String> reportPrivileges;

    @Transient
    private String authority;
    
}

package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import jakarta.persistence.Transient;
import lombok.Data;

@Data
public class RoleDTO {

    private Long id;

    private String name;
	
    private String level;
    @Transient
    private String authority;
    
}

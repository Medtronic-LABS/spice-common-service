package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.util.Date;

@Data
public class ProgramListDTO {
    private Long id;
    
    private String name;
    
    private Long tenantId;
    
    private boolean isActive;
    
    private Date createdAt;
}

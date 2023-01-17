package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;

import lombok.Data;

@Data
public class ProgramListDTO {
    private Long id;
    
    private String name;
    
    private Long tenantId;
    
    private boolean isActive;
    
    private Date createdAt;
}

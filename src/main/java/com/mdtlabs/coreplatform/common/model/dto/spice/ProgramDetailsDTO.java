package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Set;

import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Site;

import lombok.Data;

@Data
public class ProgramDetailsDTO {
    private Long id;
    
    private boolean isDeleted;

    private boolean isActive;

    private String name;

    private Country country;
    
    private Long tenantId;

    private Set<Site> sites;
}

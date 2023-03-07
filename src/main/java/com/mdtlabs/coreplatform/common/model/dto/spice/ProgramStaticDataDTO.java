package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Set;

import org.modelmapper.ModelMapper;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.model.entity.Site;

import lombok.Data;

/**
 * <p>
 * This class is an DTO class for Program entity.
 * </p>
 * 
 * @author Niraimathi S created on Feb 17, 2023
 *
 */
@Data
public class ProgramStaticDataDTO {
    private Long id;
    
    private String name;
    
    private Set<Site> sites;
    
    private Long tenantId;
    
    public Set<ParentOrganizationDTO> getSites() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(sites, new TypeToken<Set<ParentOrganizationDTO>>() {
        }.getType());
    }
}

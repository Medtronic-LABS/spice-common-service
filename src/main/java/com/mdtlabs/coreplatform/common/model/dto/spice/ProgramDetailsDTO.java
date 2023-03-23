package com.mdtlabs.coreplatform.common.model.dto.spice;

import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import lombok.Data;
import org.modelmapper.ModelMapper;

import java.util.Set;
import java.util.stream.Collectors;

@Data
public class ProgramDetailsDTO {

    private Long id;
    
    private boolean isDeleted;

    private boolean isActive;

    private String name;

    private Country country;
    
    private Long tenantId;

    private Set<Site> sites;

    private Set<Site> deletedSites;

    public Set<SiteDTO> getSites(){
		return sites.stream().map(site -> 
            new ModelMapper().map(site, SiteDTO.class)
        ).collect(Collectors.toSet());
    }

    public Set<Long> getDeletedSites() {
        return deletedSites.stream().map(
            BaseEntity::getId
        ).collect(Collectors.toSet());
    }

    public CountryDTO getCountry() {
		return new ModelMapper().map(country, CountryDTO.class);
	}

}

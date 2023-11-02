package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;
import java.util.Map;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;

import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.County;
import com.mdtlabs.coreplatform.common.model.entity.Subcounty;

import lombok.Data;

/**
 * 
 * This class is a Data transfer object for static data service. It contains all
 * the meta data requested.
 * 
 */
@Data
public class StaticDataMetaDTO {

    private List<Country> countries;

    private List<County> counties;

    private List<Subcounty> subcounties;

    private Map<String, Object> cvdRiskAlgorithms;
    
    private Map<String, Boolean> clinicalWorkflow;
    
    private Map<String, String> enrollment;
    
    private Map<String, String> screening;
    
    private Map<String, String> assessment;
        
    public List<CountryDTO> getCountries() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(countries, new TypeToken<List<CountryDTO>>() {
        }.getType());
    }

    public List<CountyDTO> getCounties() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(counties, new TypeToken<List<CountyDTO>>() {
        }.getType());
    }

    public List<SubCountyListDTO> getSubcounties() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(subcounties, new TypeToken<List<SubCountyListDTO>>() {
        }.getType());
    }
    
}

package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;
import java.util.Map;

import org.modelmapper.ModelMapper;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.County;
import com.mdtlabs.coreplatform.common.model.entity.Program;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.Subcounty;
import com.mdtlabs.coreplatform.common.model.entity.spice.Diagnosis;
import com.mdtlabs.coreplatform.common.model.entity.spice.DosageForm;
import com.mdtlabs.coreplatform.common.model.entity.spice.DosageFrequency;
import com.mdtlabs.coreplatform.common.model.entity.spice.MedicalCompliance;
import com.mdtlabs.coreplatform.common.model.entity.spice.NutritionLifestyle;
import com.mdtlabs.coreplatform.common.model.entity.spice.Reason;
import com.mdtlabs.coreplatform.common.model.entity.spice.SideMenu;
import com.mdtlabs.coreplatform.common.model.entity.spice.Symptom;
import com.mdtlabs.coreplatform.common.model.entity.spice.Unit;

import lombok.Data;

/**
 * 
 * This class is a Data transfer object for static data service. It contains all
 * the meta data requested.
 * 
 */
@Data
public class StaticDataDTO {
    private List<Site> operatingSites;

    private List<SideMenu> menus;

    private List<Program> programs;

    private List<MedicalCompliance> medicalCompliances;

    private List<Diagnosis> diagnosis;

    private List<Country> countries;

    private List<County> counties;

    private List<Subcounty> subcounties;

    private List<DosageForm> dosageForm;

    private List<DosageFrequency> dosageFrequency;

    private List<Reason> reasons;

    private List<Unit> units;

    private List<NutritionLifestyle> nutritionLifestyle;

    private List<Symptom> symptoms;

    private Map<String, Object> cvdRiskAlgorithms;
    
    private Site defaultSite;
    
    private List<SiteDTO> sites;
    
    private Long accountId;
    
    private Long operatingUnitId;
    
    private Map<String, Boolean> clinicalWorkflow;
    
    private Map<String, Boolean> customizedWorkflow;
    
    private Map<String, String> enrollment;
    
    private Map<String, String> screening;
    
    private Map<String, String> assessment;
    
    private List<Map<String, String>> mentalHealth;

    public List<SideMenuDTO> getMenus() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(menus, new TypeToken<List<SideMenuDTO>>() {
        }.getType());
    }

//    
    public List<ProgramStaticDataDTO> getPrograms() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(programs, new TypeToken<List<ProgramStaticDataDTO>>() {
        }.getType());
    }

    public List<MedicalComplianceListDTO> getMedicalCompliances() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(medicalCompliances, new TypeToken<List<MedicalComplianceListDTO>>() {
        }.getType());
    }

    public List<DiagnosisListDTO> getDiagnosis() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(diagnosis, new TypeToken<List<DiagnosisListDTO>>() {
        }.getType());
    }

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

    public List<DosageFormDTO> getDosageForm() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(dosageForm, new TypeToken<List<DosageFormDTO>>() {
        }.getType());
    }

    public List<DosageFrequencyDTO> getDosageFrequency() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(dosageFrequency, new TypeToken<List<DosageFrequencyDTO>>() {
        }.getType());
    }

    public List<ReasonDTO> getReasons() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(reasons, new TypeToken<List<ReasonDTO>>() {
        }.getType());
    }

    public List<UnitDTO> getUnits() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(units, new TypeToken<List<UnitDTO>>() {
        }.getType());
    }

    public List<NutritionLifestyleDTO> getNutritionLifestyle() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(nutritionLifestyle, new TypeToken<List<NutritionLifestyleDTO>>() {
        }.getType());
    }

    public List<SymptomListDTO> getSymptoms() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(symptoms, new TypeToken<List<SymptomListDTO>>() {
        }.getType());
    }
    
    public List<SiteDTO> getOperatingSites() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(operatingSites, new TypeToken<List<SiteDTO>>() {
        }.getType());
    }
    
    public SiteDTO getDefaultSite() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(defaultSite, SiteDTO.class);
    }
}

package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;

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

    private List<DosageForm> dosageForm;

    private List<DosageFrequency> dosageFrequency;

    private List<Reason> reasons;

    private List<Unit> units;

    private List<NutritionLifestyle> nutritionLifestyle;

    private List<Symptom> symptoms;

    private Map<String, Object> cvdRiskAlgorithms;

    private Site defaultSite;

    private List<SiteResponseDTO> sites;

    private Long accountId;

    private Long operatingUnitId;

    private Map<String, Boolean> clinicalWorkflow;

    private List<Map<String, Object>> customizedWorkflow;

    private Map<String, String> enrollment;

    private Map<String, String> screening;

    private Map<String, String> assessment;

    private List<Map<String, String>> mentalHealth;

    private List<CultureDTO> cultures;

    public List<ProgramStaticDataDTO> getPrograms() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(programs, new TypeToken<List<ProgramStaticDataDTO>>() {
        }.getType());
    }

    public List<MedicalComplianceListDTO> getMedicalCompliances() {
        if (!Objects.isNull(medicalCompliances)) {
            ModelMapper modelMapper = new ModelMapper();
            return modelMapper.map(medicalCompliances, new TypeToken<List<MedicalComplianceListDTO>>() {
            }.getType());
        }
        return null;
    }

    public List<DiagnosisListDTO> getDiagnosis() {
        if (!Objects.isNull(diagnosis)) {
            ModelMapper modelMapper = new ModelMapper();
            return modelMapper.map(diagnosis, new TypeToken<List<DiagnosisListDTO>>() {
            }.getType());
        }
        return null;

    }

    public List<DosageFormDTO> getDosageForm() {
        if (!Objects.isNull(dosageForm)) {

            ModelMapper modelMapper = new ModelMapper();
            return modelMapper.map(dosageForm, new TypeToken<List<DosageFormDTO>>() {
            }.getType());
        }
        return null;

    }

    public List<DosageFrequencyDTO> getDosageFrequency() {
        if (!Objects.isNull(dosageFrequency)) {

            ModelMapper modelMapper = new ModelMapper();
            return modelMapper.map(dosageFrequency, new TypeToken<List<DosageFrequencyDTO>>() {
            }.getType());
        }
        return null;
    }

    public List<ReasonDTO> getReasons() {
        if (!Objects.isNull(reasons)) {

            ModelMapper modelMapper = new ModelMapper();
            return modelMapper.map(reasons, new TypeToken<List<ReasonDTO>>() {
            }.getType());
        }
        return null;

    }

    public List<UnitDTO> getUnits() {
        if (!Objects.isNull(units)) {

            ModelMapper modelMapper = new ModelMapper();
            return modelMapper.map(units, new TypeToken<List<UnitDTO>>() {
            }.getType());
        }
        return null;
    }

    public List<NutritionLifestyleDTO> getNutritionLifestyle() {
        if (!Objects.isNull(nutritionLifestyle)) {

            ModelMapper modelMapper = new ModelMapper();
            return modelMapper.map(nutritionLifestyle, new TypeToken<List<NutritionLifestyleDTO>>() {
            }.getType());
        }
        return null;
    }

    public List<SymptomListDTO> getSymptoms() {
        if (!Objects.isNull(symptoms)) {

            ModelMapper modelMapper = new ModelMapper();
            return modelMapper.map(symptoms, new TypeToken<List<SymptomListDTO>>() {
            }.getType());
        }
        return null;
    }

    public List<SiteResponseDTO> getOperatingSites() {
        if (!Objects.isNull(operatingSites)) {

            ModelMapper modelMapper = new ModelMapper();
            return modelMapper.map(operatingSites, new TypeToken<List<SiteResponseDTO>>() {
            }.getType());
        }
        return null;
    }

    public SiteResponseDTO getDefaultSite() {
        if (!Objects.isNull(defaultSite)) {

            ModelMapper modelMapper = new ModelMapper();
            return modelMapper.map(defaultSite, SiteResponseDTO.class);
        }
        return null;
    }

}

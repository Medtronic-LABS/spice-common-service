package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;
import java.util.Map;

import org.modelmapper.ModelMapper;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.model.entity.spice.Comorbidity;
import com.mdtlabs.coreplatform.common.model.entity.spice.Complaints;
import com.mdtlabs.coreplatform.common.model.entity.spice.Complication;
import com.mdtlabs.coreplatform.common.model.entity.spice.CurrentMedication;
import com.mdtlabs.coreplatform.common.model.entity.spice.Lifestyle;
import com.mdtlabs.coreplatform.common.model.entity.spice.PhysicalExamination;
import lombok.Data;

@Data
public class MedicalReviewStaticDataDTO {
	private List<Comorbidity> comorbidity;

	private List<Complication> complications;

	private List<CurrentMedication> currentMedication;

	private List<PhysicalExamination> physicalExamination;

	private List<Lifestyle> lifestyle;

	private List<Complaints> complaints;
	
	private Map<String, Object> treatmentPlanFormData;
	
    public List<MedicalReviewStaticDataListDTO> getComorbidity() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(comorbidity, new TypeToken<List<MedicalReviewStaticDataListDTO>>() {
        }.getType());
    }

    public List<MedicalReviewStaticDataListDTO> getcomplications() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(complications, new TypeToken<List<MedicalReviewStaticDataListDTO>>() {
        }.getType());
    }
    
    public List<CurrentMedicationListDTO> getCurrentMedication() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(currentMedication, new TypeToken<List<CurrentMedicationListDTO>>() {
        }.getType());
    }
    
    public List<MedicalReviewStaticDataListDTO> getPhysicalExamination() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(physicalExamination, new TypeToken<List<MedicalReviewStaticDataListDTO>>() {
        }.getType());
    }
    
    public List<LifestyleListDTO> getLifestyle() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(lifestyle, new TypeToken<List<LifestyleListDTO>>() {
        }.getType());
    }
    
    public List<MedicalReviewStaticDataListDTO> getComplaints() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(complaints, new TypeToken<List<MedicalReviewStaticDataListDTO>>() {
        }.getType());
    }

}

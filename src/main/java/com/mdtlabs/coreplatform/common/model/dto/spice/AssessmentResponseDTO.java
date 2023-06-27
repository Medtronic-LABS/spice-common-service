package com.mdtlabs.coreplatform.common.model.dto.spice;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientMedicalCompliance;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientSymptom;
import lombok.Data;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;

import java.util.List;

/**
 * <p>
 * Assessment Response DTO class is used to get the Assessment response DTO information.
 * This is the response structure of Asessment information
 * </p>
 *
 * @author Jeyaharini T A created on Jun 30, 2022
 *
 */
@Data
public class AssessmentResponseDTO {

	private PatientDetailDTO patientDetails;

	private GlucoseLogDTO glucoseLog;

	private BpLogDTO bpLog;

	private MentalHealthDTO phq4;

	private List<PatientSymptomDTO> symptoms;

	private List<PatientComplianceDTO> medicalCompliance;

	private String riskLevel;

	private String riskMessage;

	private List<String> confirmDiagnosis;

	private PregnancyAncDTO pregnancyAnc;

	private MentalHealthDTO phq9;

	private MentalHealthDTO gad7;

	public void setSymptoms(List<PatientSymptom> symptoms) {
		ModelMapper mapper = new ModelMapper();
		this.symptoms = mapper.map(symptoms, new TypeToken<List<PatientSymptomDTO>>() {
		}.getType());
	}

	public void setMedicalCompliance(List<PatientMedicalCompliance> medicalCompliance) {
		ModelMapper mapper = new ModelMapper();
		this.medicalCompliance = mapper.map(medicalCompliance, new TypeToken<List<PatientComplianceDTO>>() {
		}.getType());
	}
}

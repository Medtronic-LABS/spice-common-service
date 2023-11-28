package com.mdtlabs.coreplatform.common.model.dto.fhir;


import java.util.List;

import javax.validation.constraints.NotNull;

import com.mdtlabs.coreplatform.common.constants.fhir.FhirConstants;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealth;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientAssessment;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientMedicalCompliance;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientPregnancyDetails;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientSymptom;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientTracker;
import com.mdtlabs.coreplatform.common.model.entity.spice.RedRiskNotification;
import lombok.Data;



/**
 * <p>
 *   This class is an Request DTO class for FhirAssessmentRequest.
 * </p>
 *
 * @author Yogeshwaran M created on 17 Nov 2023
 */
@Data
public class FhirAssessmentRequestDto {

    @NotNull(message = FhirConstants.TYPE_NOT_NULL_MESSAGE)
    private String type;

    private BpLog bpLog;

    private GlucoseLog glucoseLog;

    private MentalHealth mentalHealth;

    private List<PatientSymptom> patientSymptomList;

    private PatientPregnancyDetails patientPregnancyDetails;

    private RedRiskNotification redRiskNotification;

    private List<PatientMedicalCompliance> patientMedicalComplianceList;

    private PatientAssessment patientAssessment;

    private PatientTracker patientTracker;

    private Long createdBy;

    private Long updatedBy ;

    private Long patientTrackId;

}

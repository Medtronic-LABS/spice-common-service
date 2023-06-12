package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;
import java.util.List;

import lombok.Data;

@Data
public class PatientPsychologyRequestDTO {
	
	private List<String> clinicianNotes;

    private Long referredBy;

    private Date referredDate;

    private String referredByDisplay;

    private Long patientTrackId;

    private Long patientVisitId;

	private String roleName;
	
	private boolean isCounselor;
	
	private Long tenantId;
	
	private boolean isCounselorHistoryRequired;
	    
    private List<CounselorAssessmentDTO> counselorAssessments;
    
    private String counselorAssessment;
    
    private Long id;
}

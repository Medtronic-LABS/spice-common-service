package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;

import lombok.Data;

@Data
public class PatientPsychologyResponseDTO {

	private Long id;

	private ReviewerDetailsDTO referredBy;

	private ReviewerDetailsDTO assessedBy;

	private Date referredDate;

	private Date assessedDate;

	private String clinicianNote;

	private String counselorAssessment;

}

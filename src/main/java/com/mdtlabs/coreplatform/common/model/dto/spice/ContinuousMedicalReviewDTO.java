package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.util.Set;

@Data
public class ContinuousMedicalReviewDTO extends CommonRequestDTO {

	private Set<Long> physicalExams;

	private Set<Long> complaints;

	private String complaintComments;

	private String physicalExamComments;

	private String clinicalNote;
}

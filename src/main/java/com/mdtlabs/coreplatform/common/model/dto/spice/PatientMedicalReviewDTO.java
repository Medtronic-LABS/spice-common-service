package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.util.Date;
import java.util.Map;
import java.util.Set;

@Data
public class PatientMedicalReviewDTO {

    private Long id;

    private Long patientVisitId;
    
    private Set<Map<String, String>> physicalExams;

    private Set<Map<String, String>> complaints;

    private String physicalExamComments;

    private String compliantComments;

    private Date reviewedAt;

    private String clinicalNote;

    public PatientMedicalReviewDTO(Long id, Long patientVisitId, Set<Map<String, String>> physicalExams, Set<Map<String, String>> complaints,
            String physicalExamComments, String compliantComments, Date reviewedAt, String clinicalNote) {
        this.id = id;
        this.patientVisitId = patientVisitId;
        this.physicalExams = physicalExams;
        this.complaints = complaints;
        this.physicalExamComments = physicalExamComments;
        this.compliantComments = compliantComments;
        this.reviewedAt = reviewedAt;
        this.clinicalNote = clinicalNote;
    }

    
}

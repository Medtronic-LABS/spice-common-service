package com.mdtlabs.coreplatform.common.model.dto.cfr;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserPerformanceDTO {

    private String firstName;
    private String lastName;
    private String userName;
    private String userRole;
    private Long screeningCount;
    private Long enrollmentCount;
    private Long bpAssessmentCount;
    private Long bgAssessmentCount;
    private Long medicalReviewCount;
    private Long nutritionLifestyleCount;
    private Long labTestCount;
    private Long prescriptionCount;
}

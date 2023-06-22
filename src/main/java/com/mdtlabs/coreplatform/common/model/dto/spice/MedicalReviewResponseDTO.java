package com.mdtlabs.coreplatform.common.model.dto.spice;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTest;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * This is DTO class for medical review response
 */
@Data
@JsonInclude(value =  JsonInclude.Include.NON_NULL)
public class MedicalReviewResponseDTO {

    private DiagnosisDetailsDTO patientDetails;

    private List<PatientMedicalReviewDTO> medicalReviews;

    private List<Map<String, Object>> patientReviewDates;

    private List<PatientMedicalReviewDTO> patientMedicalReview;

    private List<PrescriptionResponseDTO> prescriptions;

    private List<PatientLabTest> investigations;

    private ReviewerDetailsDTO reviewerDetails;

    private Boolean isSigned;

    private Date reviewedAt;
    
    private String medicalReviewFrequency;

    private Boolean isPregnant;

    private Boolean isInitialPregnancyReview;

    private Date lastMenstrualPeriodDate;

    private Date estimatedDeliveryDate;
    
    public MedicalReviewResponseDTO(DiagnosisDetailsDTO patientDetails, List<PatientMedicalReviewDTO> medicalReviews,
            List<Map<String, Object>> patientReviewDates, List<PatientMedicalReviewDTO> patientMedicalReview,
            List<PrescriptionResponseDTO> prescriptions, List<PatientLabTest> investigations, ReviewerDetailsDTO reviewerDetails,
            Boolean isSigned, Date reviewedAt, String medicalReviewFrequency) {
        this.patientDetails = patientDetails;
        this.medicalReviews = medicalReviews;
        this.patientReviewDates = patientReviewDates;
        this.patientMedicalReview = patientMedicalReview;
        this.prescriptions = prescriptions;
        this.investigations = investigations;
        this.reviewerDetails = reviewerDetails;
        this.isSigned = isSigned;
        this.reviewedAt = reviewedAt;
        this.medicalReviewFrequency = medicalReviewFrequency;
    }

    public MedicalReviewResponseDTO() {
    }

    public MedicalReviewResponseDTO(List<Map<String, Object>> patientReviewDates, List<PatientMedicalReviewDTO> patientMedicalReview) {
        this.patientReviewDates = patientReviewDates;
        this.patientMedicalReview = patientMedicalReview;
    }

    
}

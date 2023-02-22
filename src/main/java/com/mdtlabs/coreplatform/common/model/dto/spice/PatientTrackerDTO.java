package com.mdtlabs.coreplatform.common.model.dto.spice;

import com.mdtlabs.coreplatform.common.model.entity.spice.BpLogDetails;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * This class is a DTO for PatientTracker entity.
 * 
 * @author Karthick M created on Feb 07, 2023
 *
 */
@Data
public class PatientTrackerDTO {
    private Long id;

    private String nationalId;

    private String firstName;

    private String lastName;

    private Date dateOfBirth;

    private Integer age;

    private String gender;

    private String phoneNumber;

    private String phoneNumberCategory;

    private Double height;

    private Double weight;

    private Double bmi;

    private Boolean isRegularSmoker;

    private Long tenantId;

    private Long programId;

    private Long patientId;

    private Integer avgSystolic;

    private Integer avgDiastolic;

    private String glucoseUnit;

    private String glucoseType;

    private Integer glucoseValue;

    private String cvdRiskLevel;

    private Integer cvdRiskScore;

    private Long screeningLogId;

    private Boolean isObservation;

    private Boolean isScreening;

    private Date enrollmentAt;

    private Date lastAssessmentDate;

    private Boolean isConfirmDiagnosis;

    private String diagnosisComments;

    private List<String> confirmDiagnosis;

    private List<String> provisionalDiagnosis;

    private boolean isInitialReview;

    private Integer phq4Score;

    private String phq4RiskLevel;

    private Integer phq4FirstScore;

    private Integer phq4SecondScore;

    private Integer phq9Score;

    private Integer gad7Score;

    private String phq9RiskLevel;

    private String riskLevel;

    private Date lastMenstrualPeriodDate;

    private Boolean isPregnant;

    private Date estimatedDeliveryDate;

    private boolean isRedRiskPatient;

    private Boolean isPhq9;

    private Boolean isGad7;

    private List<BpLogDetails> bpLogDetails;

    private GlucoseLogDTO glucoseLogDetails;

    private PrescriberDTO prescriberDetails;

    private List<LifestyleDTO> patientLifestyles;
    
    private Boolean isHtnDiagnosis;
    
    private Boolean isDiabetesDiagnosis;
    
}

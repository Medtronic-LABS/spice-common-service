package com.mdtlabs.coreplatform.common.model.dto.cfr;

import java.util.Date;
import java.util.Objects;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.constants.cfr.CfrConstants;

import lombok.Data;

/**
 * <p>
 * Data transfer object for the assessment patient details.
 * </p>
 *
 * @author Vishwaeaswaran M.
 */
@Data
public class AssessmentPatientDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String gender;
    private Integer age;
    private Float height;
    private Float weight;
    private Float bmi;
    private Date dateOfBirth;
    private String landmark;
    private Date lastAssessmentDate;
    private String provisionalDiagnosis;
    private String confirmDiagnosis;
    private String countyName;
    private String subCountyName;
    private Date createdAt;
    private Long programId;
    private String cvdRiskLevel;
    private String bpCheckFrequency;
    private String bgCheckFrequency;
    private Date lastBpCheckDate;
    private Date lastGlucoseCheckDate;
    private String assessmentType;
    private Long daysSinceLastBp;
    private Long daysSinceLastBg;
    private Date nextMedicalReviewDate;
    private Date nextBgAssesmentDate;
    private Date nextBpAssesmentDate;

    public void setDateOfBirth(Date dateOfBirth) {
        if (!Objects.isNull(dateOfBirth)) {
            this.dateOfBirth = new Date(dateOfBirth.getTime());
        }
    }

    /**
     * <p>
     * Set the provisional diagnosis with following regex pattern.
     * </p>
     *
     * @param provisionalDiagnosis provisional diagnosis of the patient.
     */
    public void setProvisionalDiagnosis(String provisionalDiagnosis) {
        if (Objects.nonNull(provisionalDiagnosis)) {
            this.provisionalDiagnosis = provisionalDiagnosis.replaceAll(CfrConstants.DIAGNOSIS_REGEX_PATTERN,
                    Constants.EMPTY).replaceAll(Constants.COMMA, CfrConstants.COMMA_SPACE);
        }
    }

    /**
     * <p>
     * Set the confirmDiagnosis with following regex pattern.
     * </p>
     *
     * @param confirmDiagnosis confirm diagnosis of the patient.
     */
    public void setConfirmDiagnosis(String confirmDiagnosis) {
        if (Objects.nonNull(confirmDiagnosis)) {
            this.confirmDiagnosis = confirmDiagnosis.replaceAll(CfrConstants.DIAGNOSIS_REGEX_PATTERN,
                    Constants.EMPTY).replaceAll(Constants.COMMA, CfrConstants.COMMA_SPACE);
        }
    }
}

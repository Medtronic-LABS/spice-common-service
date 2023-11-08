package com.mdtlabs.coreplatform.common.model.dto.cfr;

import java.util.Date;
import java.util.Objects;

import lombok.Data;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.constants.cfr.CfrConstants;

/**
 * <p>
 * Data transfer object for the screened patient details.
 * </p>
 *
 * @author Vishwaeaswaran M.
 */
@Data
public class ScreenedPatientDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String gender;
    private Integer age;
    private Float height;
    private Float weight;
    private String countyName;
    private String subCountyName;
    private Float bmi;
    private Date dateOfBirth;
    private String confirmDiagnosis;
    private Boolean htnOnTreatment;
    private Boolean dbmOnTreatment;
    private Integer systolic1;
    private Integer diastolic1;
    private Integer pulse1;
    private Integer systolic2;
    private Integer diastolic2;
    private Integer pulse2;
    private Float rbs;
    private Float fbs;
    private Date postMeal;
    private String referAssessment;
    private Date createdAt;
    private Float hba1c;
    private Long programId;
    private String hba1cUnit;

    public void setDateOfBirth(Date dateOfBirth) {
        if (Objects.nonNull(dateOfBirth)) {
            this.dateOfBirth = new Date(dateOfBirth.getTime());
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
        if (!Objects.isNull(confirmDiagnosis)) {
            this.confirmDiagnosis = confirmDiagnosis.replaceAll(CfrConstants.DIAGNOSIS_REGEX_PATTERN,
                    Constants.EMPTY).replaceAll(Constants.COMMA, CfrConstants.COMMA_SPACE);
        }
    }
}

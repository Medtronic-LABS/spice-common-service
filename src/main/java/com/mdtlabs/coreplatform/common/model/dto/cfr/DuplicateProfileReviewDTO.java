package com.mdtlabs.coreplatform.common.model.dto.cfr;

import java.util.Objects;

import com.mdtlabs.coreplatform.common.Constants;

import lombok.Data;

/**
 * <p>
 * Duplicate profile review DTO class used to store duplicate patient review
 * profiles details.
 * </p>
 *
 * @author Niraimathi S
 */
@Data
public class DuplicateProfileReviewDTO {

    private String firstName;

    private String middleName;

    private String lastName;

    private String phoneNumber;

    private Integer age;

    private String gender;

    private String village;

    private String nationalId;

    private String phoneNumberCategory;

    private String landmark;

    private int profileOrder;

    private long patientTrackId;

    private String confirmDiagnosis;

    private String diagnosis;

    /**
     * <p>
     * Getter method for getting HTN and DM values based on confirm diagnosis
     * values.
     * </p>
     *
     * @return String - Diagnosis values
     */
    public String getDiagnosis() {
        if (confirmDiagnosis.contains(Constants.DIABETES)) {
            diagnosis = Constants.DM;
        }
        if (confirmDiagnosis.contains(Constants.HYPERTENSION)) {
            diagnosis = Objects.isNull(diagnosis) || diagnosis.isEmpty() ? Constants.HTN
                    : diagnosis + Constants.COMMA + Constants.SPACE + Constants.HTN;
        }
        return diagnosis;
    }

}

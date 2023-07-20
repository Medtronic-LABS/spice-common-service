package com.mdtlabs.coreplatform.common.model.dto.cfr;

import java.util.Objects;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.constants.cfr.CfrConstants;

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
    
    private String nationalId;

    private Integer age;

    private String gender;
    
    private String phoneNumber;

    private String phoneNumberCategory;
    
    private String village;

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
        if (confirmDiagnosis.contains(CfrConstants.DIABETES)) {
            diagnosis = CfrConstants.DM;
        }
        if (confirmDiagnosis.contains(CfrConstants.HYPERTENSION)) {
            diagnosis = Objects.isNull(diagnosis) || diagnosis.isEmpty() ? CfrConstants.HTN
                    : diagnosis + Constants.COMMA + Constants.SPACE + CfrConstants.HTN;
        }
        return diagnosis;
    }

}

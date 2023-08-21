package com.mdtlabs.coreplatform.common.model.dto.cfr;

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
}

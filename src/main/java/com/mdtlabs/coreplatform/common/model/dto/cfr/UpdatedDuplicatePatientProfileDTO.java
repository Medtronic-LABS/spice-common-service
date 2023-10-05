package com.mdtlabs.coreplatform.common.model.dto.cfr;

import javax.validation.constraints.NotNull;

import com.mdtlabs.coreplatform.common.ErrorConstants;

import lombok.Data;

/**
 * <p>
 * This class is a DTO class for UpdateDuplicatePatientProfile entity.
 * </p>
 *
 * @author Niraimathi S
 *
 */
@Data
public class UpdatedDuplicatePatientProfileDTO {
    
    private Long id;

    @NotNull(message = ErrorConstants.NATIONAL_ID_NOT_NULL)
    private String nationalId;
    
    @NotNull(message = ErrorConstants.FIRST_NAME_NOT_NULL)
    private String firstName;

    private String middleName;

    @NotNull(message = ErrorConstants.LAST_NAME_NOT_NULL)
    private String lastName;

    @NotNull(message = ErrorConstants.AGE_NOT_NULL)
    private Integer age;

    @NotNull(message = ErrorConstants.GENDER_NOT_NULL)
    private String gender;

    @NotNull(message = ErrorConstants.PHONE_NUMBER_NOT_NULL)
    private String phoneNumber;

    @NotNull(message = ErrorConstants.PHONE_NUMBER_CATEGORY_NOT_NULL)
    private String phoneNumberCategory;

    private String village;

    private String landmark;

    private Long subCountyId;

    @NotNull(message = ErrorConstants.MAIN_TRACKER_ID_NOT_NULL)
    private Long primaryPatientTrackId;

    @NotNull(message = ErrorConstants.SUSPECTED_TRACKER_ID_NOT_NULL)
    private Long suspectedPatientTrackId;
    
    private Long groupId;

    @NotNull(message = ErrorConstants.PROGRAM_ID_NOT_EMPTY)
    private Long programId;
}

package com.mdtlabs.coreplatform.common.model.dto.cfr;

import java.util.Date;
import java.util.List;

import lombok.Data;

/**
 * <p>
 * Data transfer object class for Duplicate profile entity.
 * </p>
 *
 * @author Gopinath R.
 */
@Data
public class DuplicateProfilePreviewDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String middleName;
    private String phoneNumber;
    private String phoneNumberCategory;
    private Integer age;
    private String gender;
    private String village;
    private String landmark;
    private String subCountyName;
    private String nationalId;
    private List<String> selectedFields; 
    private Long groupId;
    private Long subCountyId;
    private Long profileOrder;
    private Date lastAssessmentDate;
    private Long programId;
}
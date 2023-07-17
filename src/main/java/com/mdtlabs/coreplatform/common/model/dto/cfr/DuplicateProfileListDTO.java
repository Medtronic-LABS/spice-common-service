package com.mdtlabs.coreplatform.common.model.dto.cfr;

import lombok.Data;

/**
 * <p>
 * Data transfer object class for Duplicate profile entity.
 * </p>
 *
 * @author Gopinath R.
 */
@Data
public class DuplicateProfileListDTO {
    private Long patientTrackId;
    private String firstName;
    private String lastName;
    private String age;
    private String phoneNumber;
    private Long profileCount;
    private Long groupId;
    private Boolean isUnsure;
}

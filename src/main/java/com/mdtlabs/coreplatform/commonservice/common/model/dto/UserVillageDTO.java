package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;

/**
 * This class is for user preferences DTO
 *
 * @author Nandhakumar Karthikeyan created on July 31, 2024
 */
@Data
public class UserVillageDTO {

    private Long id;

    private String firstName;

    private String lastName;

    private Long villageId;

    private String villageName;

    private String fhirId;

}

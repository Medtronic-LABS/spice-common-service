package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for user–chiefdom (upazila) assignment (Area Manager). Display: chiefdom/upazila name.
 */
@Data
@NoArgsConstructor
public class UserChiefdomDTO {

    private Long id;
    private Long userId;
    private Long chiefdomId;
    private String chiefdomName;
}

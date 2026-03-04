package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for user–district assignment (AM/DM). Display: district name.
 */
@Data
@NoArgsConstructor
public class UserDistrictDTO {

    private Long id;
    private Long userId;
    private Long districtId;
    private String districtName;
}

package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for Branch create/update. Validation: name, code, currentAccountCode non-blank; code unique per tenant.
 */
@Data
@NoArgsConstructor
public class BranchRequestDTO {

    private Long id;
    private String name;
    private String code;
    private String currentAccountCode;
    private Long districtId;
    private Long chiefdomId;
    private Integer skPositionCount;
    private Integer ssPositionCount;
    private Integer poPositionCount;
    private Integer foPositionCount;
    private Boolean isActive;
}

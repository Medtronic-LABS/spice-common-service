package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Branch (response). Division fields omitted in current scope (future activity).
 */
@Data
@NoArgsConstructor
public class BranchDTO {

    private Long id;
    private String name;
    private String code;
    private String currentAccountCode;
    private Long districtId;
    private String districtName;
    private Long chiefdomId;
    private String chiefdomName;
    private Integer skPositionCount;
    private Integer ssPositionCount;
    private Integer poPositionCount;
    private Integer foPositionCount;
    private Boolean isActive;
}

package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for user–branch assignment (display: branch name, code).
 */
@Data
@NoArgsConstructor
public class UserBranchDTO {

    private Long id;
    private Long userId;
    private Long branchId;
    private String branchName;
    private String branchCode;
}

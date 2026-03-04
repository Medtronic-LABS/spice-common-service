package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * List request for Branch: search by name/code (searchTerm from PaginateDTO) and pagination/sort.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BranchListRequestDTO extends PaginateDTO {

    public BranchListRequestDTO() {
        super();
    }
}

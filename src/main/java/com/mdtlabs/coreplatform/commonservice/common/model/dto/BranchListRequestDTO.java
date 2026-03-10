package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * List request for Branch: search by name/code (searchTerm from PaginateDTO), pagination/sort,
 * and optional filters (Phase 3): countryId, districtIds, chiefdomIds.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BranchListRequestDTO extends PaginateDTO {

    /** Optional: filter branches by country (via district–country hierarchy). */
    private Long countryId;
    /** Optional: filter branches by one or more district IDs. */
    private List<Long> districtIds;
    /** Optional: filter branches by one or more chiefdom (upazila) IDs. */
    private List<Long> chiefdomIds;

    public BranchListRequestDTO() {
        super();
    }
}

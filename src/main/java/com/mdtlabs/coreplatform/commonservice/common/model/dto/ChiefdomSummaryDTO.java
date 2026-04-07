package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lean summary DTO for Chiefdom (Upazila) used inside {@link UserResponseDTO}.
 * Kept in common-service to avoid a circular dependency with admin-service's ChiefdomDTO.
 */
@Data
@NoArgsConstructor
public class ChiefdomSummaryDTO {

    private Long id;

    private String name;

    private String code;

    private Long tenantId;

    private Long districtId;

    private Long countryId;

    private String districtName;

    private Long healthFacilityCount;

    private Object users;

    private Long districtTenantId;

    public ChiefdomSummaryDTO(Long id, String name, String code, Long tenantId, Long districtId, Long countryId) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.tenantId = tenantId;
        this.districtId = districtId;
        this.countryId = countryId;
    }
}

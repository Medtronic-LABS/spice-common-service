package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lean summary DTO for District used inside {@link UserResponseDTO}.
 * Kept in common-service to avoid a circular dependency with admin-service's DistrictDTO.
 */
@Data
@NoArgsConstructor
public class DistrictSummaryDTO {

    private Long id;

    private String name;

    private String code;

    private Long tenantId;

    private Object users;

    private String status;

    private Long countryId;

    private Date updatedAt;

    public DistrictSummaryDTO(Long id, String name, String code, Long tenantId, Long countryId) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.tenantId = tenantId;
        this.countryId = countryId;
    }
}

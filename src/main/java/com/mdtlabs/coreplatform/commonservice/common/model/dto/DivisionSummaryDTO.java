package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lean summary DTO for Division used inside {@link UserResponseDTO}.
 * Kept in common-service to avoid a circular dependency with admin-service's DivisionDTO.
 */
@Data
@NoArgsConstructor
public class DivisionSummaryDTO {

    private Long id;

    private String name;

    private String code;

    private Long tenantId;

    private Long countryId;

    public DivisionSummaryDTO(Long id, String name, String code, Long tenantId, Long countryId) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.tenantId = tenantId;
        this.countryId = countryId;
    }
}

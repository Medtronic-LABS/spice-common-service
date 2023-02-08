package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

/**
 * This DTO class handles the common requests
 * 
 * @author Karthick M created on Feb 07, 2023
 */
@Data
public class CommonRequestDTO {

    private Long id;

    private Long patientTrackId;

    private Long patientVisitId;

    private Long tenantId;

    public CommonRequestDTO(Long patientTrackId) {
        this.patientTrackId = patientTrackId;
    }

    public CommonRequestDTO() {
    }
}

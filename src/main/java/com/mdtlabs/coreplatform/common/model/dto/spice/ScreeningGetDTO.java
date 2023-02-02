package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

@Data
public class ScreeningGetDTO {
    
    private boolean isAssessmentDataRequired;

    private Long patientTrackId;

    private Long screeningId;
}

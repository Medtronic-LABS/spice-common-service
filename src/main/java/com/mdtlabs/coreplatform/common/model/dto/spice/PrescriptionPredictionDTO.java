package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;

import lombok.Data;

@Data
public class PrescriptionPredictionDTO {
    
    List<GlucoseLog> recentBGLogs;

    List<PrescriptionDTO> prescriptionResults;

    public PrescriptionPredictionDTO() {
    }

    public PrescriptionPredictionDTO(List<GlucoseLog> recentBGLogs, List<PrescriptionDTO> prescriptionResults) {
        this.recentBGLogs = recentBGLogs;
        this.prescriptionResults = prescriptionResults;
    }
}

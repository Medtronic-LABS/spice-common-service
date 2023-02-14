package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.util.Set;

@Data
public class RiskAlgorithmDTO {

    private Long patientTrackId;
    
    private String glucoseType;

    private Double glucoseValue;

    private Integer avgDiastolic;

    private Integer avgSystolic;

    private Boolean isPregnant;

    private String riskLevel;

    private Set<Long> symptoms;

}
package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

@Data
public class BioMetricsDTO {

    private String gender;

    private Integer age;

    private Double height;

    private Double weight;

    private Double bmi;

    private Boolean isRegularSmoker;

    private Boolean isPregnant;

    private Boolean isphysicallyActive;

    private boolean isFamilyDiabetesHistory;

    private boolean isBeforeGestationalDiabetes;
     
}
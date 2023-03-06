package com.mdtlabs.coreplatform.common.model.dto.spice;

import org.springframework.validation.annotation.Validated;

import lombok.Data;

@Data
@Validated
public class LabTestResultRangeDTO {
    private Long id;

    private Long labTestId;

    private Integer minimumValue;

    private Integer maximumValue;

    private String unit;

    private Long unitId;

    private Integer displayOrder;

    private String displayName;
}

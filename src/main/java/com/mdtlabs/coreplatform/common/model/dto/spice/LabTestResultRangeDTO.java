package com.mdtlabs.coreplatform.common.model.dto.spice;

import javax.validation.constraints.NotNull;

import org.springframework.validation.annotation.Validated;

import lombok.Data;

import com.mdtlabs.coreplatform.common.ErrorConstants;

@Data
@Validated
public class LabTestResultRangeDTO {
    private Long id;

    private Long labTestId;

    @NotNull(message = ErrorConstants.RANGE_MIN_VALUE_NOT_NULL)
    private Double minimumValue;

    @NotNull(message = ErrorConstants.RANGE_MAX_VALUE_NOT_NULL)
    private Double maximumValue;

    @NotNull(message = ErrorConstants.RANGE_UNIT_NOT_NULL)
    private String unit;

    private Long unitId;

    @NotNull(message = ErrorConstants.RANGE_DISPLAY_ORDER_NOT_NULL)
    private Integer displayOrder;

    private String displayName;
}

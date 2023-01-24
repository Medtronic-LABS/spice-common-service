package com.mdtlabs.coreplatform.common.model.dto.spice;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.springframework.validation.annotation.Validated;

import com.mdtlabs.coreplatform.common.ErrorConstants;

import lombok.Data;

@Data
@Validated
public class LabTestResultRangeDTO {
    private Long id;

    @NotNull(message = ErrorConstants.RANGE_MIN_VALUE_NOT_NULL)
    private Integer minimumValue;

    @NotNull(message = ErrorConstants.RANGE_MAX_VALUE_NOT_NULL)
    private Integer maximumValue;

    @NotBlank(message = ErrorConstants.RANGE_UNIT_NOT_NULL)
    private String unit;

    @NotNull(message = ErrorConstants.RANGE_UNIT_ID_NOT_NULL)
    @Min(1)
    private Long unitId;

    @Min(1)
    @NotNull(message = ErrorConstants.RANGE_DISPLAY_ORDER_NOT_NULL)
    private Integer displayOrder;

    @NotBlank(message = ErrorConstants.RANGE_DISPLAY_NAME_NOT_EMPTY)
    private String displayName;
}

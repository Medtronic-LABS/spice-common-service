package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import org.springframework.validation.annotation.Validated;

import lombok.Data;

import com.mdtlabs.coreplatform.common.ErrorConstants;

@Data
@Validated
public class LabTestResultRangeRequestDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 5972366800870662104L;

    private Long labTestResultId;

    private Long id;

    @Valid
    private List<LabTestResultRangeDTO> labTestResultRanges;

    @NotNull(message = ErrorConstants.TENANT_ID_NOT_NULL)
    private Long tenantId;

}

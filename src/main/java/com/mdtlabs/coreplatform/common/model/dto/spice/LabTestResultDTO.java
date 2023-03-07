package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

import lombok.Data;

@Data
public class LabTestResultDTO {

    private Long id;

    private String name;

    private Long labTestId;

    private List<LabTestResultRangeDTO> labTestResultRanges;

    private int displayOrder;

    private Long tenantId;
    
}

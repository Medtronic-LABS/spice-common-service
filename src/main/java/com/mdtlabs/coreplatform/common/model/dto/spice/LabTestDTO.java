package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;

import lombok.Data;

@Data
public class LabTestDTO extends CommonRequestDTO {

    private String name;

    // private List<LabTestResult> labTestResults;

    private Long countryId;

    private boolean isActive;

    private int displayOrder;

    private boolean isResultTemplate;

    private Date updatedAt;

}

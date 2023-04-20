package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class FillPrescriptionResponseDTO implements Serializable {

    private Long id;
	
    private String medicationName;

    private Long medicationId;
    
    private String dosageUnitName;
    
    private String dosageUnitValue;
    
    private String dosageFormName;
    
    private String dosageFrequencyName;
    
    private String instructionNote;
    
    private Date endDate;
    
    private int remainingPrescriptionDays;
    
    private long tenantId;
    
    private long prescription;
    
    private Date createdAt;
    
    private String classificationName;
    
    private String brandName;

    private String productNumber;

}

package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * This DTO class handling the pregnancy ANC details
 *   
 */
@Data
public class PregnancyAncDTO {

    private Boolean isPregnant;

    private Boolean attendedAncClinic;

    private List<PregnancySymptomsDTO> pregnancySymptoms;

    private String pregnancyOtherSymptoms;

    private Date lastMenstrualPeriodDate;

    private Date estimatedDeliveryDate;

    private Boolean isGestationalDiabetes;
    
    private Boolean isInterestedToEnroll;
    
    private Boolean isIptDrugProvided;
    
    private Boolean isIronFolateProvided;
    
    private Boolean isMosquitoNetProvided;
}

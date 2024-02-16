package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;

/**
 * This is a DTO class for village entity.
 * 
 * @author Karthick M Created on 30 Jun 2024
 */
@Data
public class VillageDTO {

    private Long id;

    private String name;

    private String code;

    private Long chiefdomId;

    private Long countryId;

    private Long districtId;
    
}

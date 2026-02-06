package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * This is a DTO class for sub village entity.
 * 
 * @author Created for UHIS-41
 */
@Data
@NoArgsConstructor
public class SubVillageDTO {

    private Long id;

    private String name;

    private String code;

    private String type;

    private Long villageId;

    private Long chiefdomId;

    private Long countryId;

    private Long districtId;

    private String chiefdomCode;

    private String districtCode;

    public SubVillageDTO(Long id, String name, Long villageId) {
        this.id = id;
        this.name = name;
        this.villageId = villageId;
    }
}


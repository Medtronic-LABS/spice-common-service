package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.List;

import lombok.Data;

@Data
public class HealthFacilityRequestDTO {

    private Long id;
    
    private String name;

    private String type;

    private String phuFocalPersonName;

    private String phuFocalPersonNumber;
    
    private String address;

    private Long districtId;

    private Long chiefdomId;

    private String latitude;

    private String longitide;

    private String postalCode;

    private String language;

    private List<Long> linkedVillageIds;

    private List<Long> linkedSupervisorIds;

    private List<UserRequestDTO> users;

    private Long parentTenantId;

    private Long tenantId;
   
}

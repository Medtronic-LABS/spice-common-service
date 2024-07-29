package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;

import java.util.List;

/**
 * This is a DTO class for SubCounty entity.
 * 
 * @author Gopinath R Created on 29 July 2024
 */
@Data
public class SubCountyRequestDTO {

    private Long id;

    private String name;

    private Long tenantId;

    private Long countryId;

    private List<UserRequestDTO> users;

    private Long countyId;

    private Long parentOrganizationId;

}

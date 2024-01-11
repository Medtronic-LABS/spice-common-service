package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.List;

import lombok.Data;

@Data
public class CountryRequestDTO {

    private Long id;

    private String name;

    private String countryCode;

    private String unitMeasurement;

    private List<UserRequestDTO> users;

    private Long tenantId;

}

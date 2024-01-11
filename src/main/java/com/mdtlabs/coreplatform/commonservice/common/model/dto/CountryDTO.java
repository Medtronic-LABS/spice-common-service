package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;

@Data
public class CountryDTO {

    private Long id;
	
	private String name;

	private String countryCode;

	private String unitMeasurement;
    
    private Long tenantId;
}

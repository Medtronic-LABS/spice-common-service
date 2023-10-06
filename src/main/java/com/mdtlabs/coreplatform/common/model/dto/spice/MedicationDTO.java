package com.mdtlabs.coreplatform.common.model.dto.spice;

import com.mdtlabs.coreplatform.common.model.entity.spice.Category;

import lombok.Data;

@Data
public class MedicationDTO extends CommonRequestDTO {

	private String medicationName;

	private Long countryId;

	private Long classificationId;

	private Long dosageFormId;

	private String dosageFormName;
	
	private String dosageUnitName;

	private Long brandId;
	
	private String classificationName;
	
	private String brandName;
	
	private int displayOrder;

    private String type;

    private boolean status;
    
    private Long id;
    
    private Long tenantId;

	private String productNumber;
	
	private Category category;
}

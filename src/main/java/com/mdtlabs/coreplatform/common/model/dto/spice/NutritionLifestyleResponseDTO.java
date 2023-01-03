package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;
import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class NutritionLifestyleResponseDTO {
	
	private Long id;
	
	private List<Map<String, Object>> lifestyle;
	
	private Map<String, Object> referredBy;

	private Map<String, Object> assessedBy;

	private Date referredDate;

}

package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * This is DTO class for patient nutrition entity
 */
@Data
public class NutritionLifestyleResponseDTO {
	
	private Long id;
	
	private List<String> lifestyle;
	
	private ReviewerDetailsDTO referredBy;
	
	private ReviewerDetailsDTO assessedBy;
	
	private Date referredDate;
	
	private Date assessedDate;
	
	private String clinicianNote;
	
	private String lifestyleAssessment;
	
	private String otherNote;

}

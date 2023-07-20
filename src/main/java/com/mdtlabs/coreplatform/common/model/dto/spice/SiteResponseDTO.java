package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.Culture;

import lombok.Data;

/**
 * This class is a Data transfer object for Site entity.
 * 
 * @author Niraimathi S
 *
 */
@Data
public class SiteResponseDTO {
	private Long id;
	
	private String name;
	
	private Long tenantId;
	
	private List<String> roleName;
	
	private List<String> displayName;
	
	private Culture culture;

	private Boolean isQualipharmEnabledSite;
	
	private Long countryId;
	
    private Long countyId;

    private Long subCountyId;
    
    private String countryName;

	private String countyName;
	
	private String subCountyName;
	
	private String siteLevel;
	
	public MedicalReviewStaticDataListDTO getCulture() {
	    return new MedicalReviewStaticDataListDTO(culture.getId());
	}
}

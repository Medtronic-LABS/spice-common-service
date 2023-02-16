package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.model.entity.Culture;
import com.mdtlabs.coreplatform.common.model.entity.Operatingunit;
import lombok.Data;

/**
 * This class is a Data transfer object for Site entity.
 * 
 * @author Niraimathi S
 *
 */
@Data
public class SiteDTO {
	
	private List<String> roleName;
	
	private List<String> displayName;
	
	private Culture culture;
	
    private Long id;
    
    private Long tenantId;
    
    private Long createdBy = getUserValue();

    private Long updatedBy = getUserValue();

    @CreationTimestamp
    private Date createdAt;

    @UpdateTimestamp
    private Date updatedAt;

    private boolean isActive;

    private boolean isDeleted;
	
    private String name;

    private String email;

    private String addressType;

    private String addressUse;

    private String address1;

    private String address2;

    private String latitude;

    private String longitude;

    private String city;

    private String phoneNumber;

    private Float workingHours;

    private Long postalCode;

    private String siteLevel;

    private String siteType;

    private Long countryId;

    private Long countyId;

    private Long subCountyId;

    private Long accountId;

    private Operatingunit operatingUnit;

    private String refId;
    
    public MedicalReviewStaticDataListDTO getCulture() {
        return new MedicalReviewStaticDataListDTO(culture.getId());
    }
    
    /**
     * This method is used to get user value
     * 
     * @return String - user value
     */
    @JsonIgnore
    public long getUserValue() {
        if (null != UserContextHolder.getUserDto()) {
            return UserContextHolder.getUserDto().getId();
        }
        return Constants.ZERO;
    }
}

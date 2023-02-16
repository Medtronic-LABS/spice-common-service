package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;

import javax.persistence.Column;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;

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
    
    private Long createdBy = getUserValue();

    private Long updatedBy = getUserValue();

    @CreationTimestamp
    private Date createdAt;

    @UpdateTimestamp
    private Date updatedAt;

    private boolean isActive;

    private boolean isDeleted;
    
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

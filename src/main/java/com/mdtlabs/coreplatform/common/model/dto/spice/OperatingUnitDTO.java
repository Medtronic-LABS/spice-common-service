package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;

import javax.persistence.Column;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;

import lombok.Data;

@Data
public class OperatingUnitDTO {
	
    private Long id;
	
    private String name;
	
    private Long tenantId;
	
    private ParentOrganizationDTO account;
	
    private Long countryId;
    
    private Long createdBy = getUserValue();

    private Long updatedBy = getUserValue();

    private Date createdAt;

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
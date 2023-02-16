package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;

import lombok.Data;

/**
 * This class is an Data transfer object for County Entity.
 * 
 * @author Niraimathi S created on 17 Feb 2023
 *
 */
@Data
public class CountyDTO {
	
    private long id;
	
    private Long createdBy= getUserValue();

    private Long updatedBy = getUserValue();

    @CreationTimestamp
    private Date createdAt;

    @UpdateTimestamp
    private Date updatedAt;

    private boolean isActive;

    private boolean isDeleted;
    
    private String name;

    private int displayOrder;
    
    private Long countryId;
    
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

package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;

import lombok.Data;

/**
 * This class is an Data transfer object for Account Customization Entity.
 * 
 * @author Niraimathi S created on 17 Feb 2023
 *
 */
@Data
public class AccountCustomizationDTO {
    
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
    
    private String type;

    private String category;

    private String formInput;

    private Long countryId;

    private Long clinicalWorkflowId;

    private Long accountId;

    private String workflow;
    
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

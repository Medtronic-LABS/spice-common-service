package com.mdtlabs.coreplatform.common.model.dto.spice;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;

import lombok.Data;
import java.util.Date;
import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Data
public class AccountWorkflowDTO {
	
    private Long id;
	
    @NotBlank(message = ErrorConstants.ACCOUNT_NAME_NOT_NULL)
	private String name;
	
    private int maxNoOfUsers;
	
    private boolean isUsersRestricted;
	
    @NotNull(message = ErrorConstants.COUNTRY_ID_NOT_NULL)
    private Long countryId;
	
    @NotNull(message = ErrorConstants.CLINICAL_WORKFLOW_NOT_NULL)
	private List<Long> clinicalWorkflow;
   
	private List<Long> customizedWorkflow;
	
	private String reason;
	
	private String status;
	
	private Long tenantId;
    
    private Long createdBy = getUserValue();

    private Long updatedBy = getUserValue();

    @CreationTimestamp
    private Date createdAt;

    @UpdateTimestamp
    private Date updatedAt;

    private boolean isActive;

    private boolean isDeleted;
    
    private List<String> viewScreens;
    
    private String workflow;

    private String moduleType;
    
    private boolean isDefault;

    private String refId;
    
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

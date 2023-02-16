package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;
import java.util.Set;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.model.entity.spice.LabTestResult;

import lombok.Data;

@Data
public class LabTestDTO extends CommonRequestDTO {

    private String name;

    private Long countryId;

    private boolean isActive;

    private int displayOrder;

    private boolean isResultTemplate;

    @UpdateTimestamp
    private Date updatedAt;
    
    private Set<LabTestResult> labTestResults;
    
    private Long id;
    
    private Long tenantId;
    
    private Long createdBy = getUserValue();

    private Long updatedBy = getUserValue();

    @CreationTimestamp
    private Date createdAt;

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

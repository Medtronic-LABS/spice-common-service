package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLogDetails;

import lombok.Data;

/**
 * This class is a DTO for PatientTracker entity.
 * 
 * @author Karthick M created on Feb 07, 2023
 *
 */
@Data
public class PatientTreatmentPlanDTO {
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

    private String medicalReviewFrequency;

    private String bpCheckFrequency;

    private String bgCheckFrequency;

    private String hba1cCheckFrequency;

    private Boolean isProvisional = Constants.BOOLEAN_FALSE;

    private String riskLevel;

    private Long patientVisitId;

    private Long patientTrackId;

    private boolean isLatest;
    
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

package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealthDetails;
import lombok.Data;


@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MentalHealthDTO {

	private Long id;
	
    private Long createdBy = getUserValue();
    
    private Long tenantId;
    
    private Long updatedBy = getUserValue();
    
    @CreationTimestamp
    private Date createdAt;
    
    @UpdateTimestamp
    private Date updatedAt;
    
    private boolean isActive;
    
    private boolean isDeleted;

    private boolean isLatest;

    private String phq9RiskLevel;

    private Integer phq9Score;

    private String gad7RiskLevel;

    private Integer gad7Score;

    private String phq4RiskLevel;

    private Integer phq4Score;
    
    private Integer phq4FirstScore;

    private Integer phq4SecondScore;

    private Long patientTrackId;

    private List<MentalHealthDetails> phq9MentalHealth;

    private List<MentalHealthDetails> gad7MentalHealth;

    private List<MentalHealthDetails> phq4MentalHealth;

    private Long assessmentTenantId;

    public MentalHealthDTO(String phq4RiskLevel, Integer phq4Score) {
        this.phq4RiskLevel = phq4RiskLevel;
        this.phq4Score = phq4Score;
    }

    public MentalHealthDTO() {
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

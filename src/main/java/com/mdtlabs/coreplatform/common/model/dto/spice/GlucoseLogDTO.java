package com.mdtlabs.coreplatform.common.model.dto.spice;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class GlucoseLogDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    private Long id;

	private Double hba1c;
	
	private Long createdBy = getUserValue();
	
	private Long updatedBy = getUserValue();
	
	@UpdateTimestamp
	private Date updatedAt;
	
	private boolean isDeleted;
	
	private String hba1cUnit;

	private String glucoseType;

	private Double glucoseValue;

	private Date lastMealTime;

	private Date glucoseDateTime;
	
	private Date hba1cDateTime;

	private String glucoseUnit;

	private String type;

	private Boolean isBeforeDiabetesDiagnosis;

	private Long glucoseId;

	private boolean isLatest;
	
	private Long patientTrackId;
	
	private boolean isUpdatedFromEnrollment;
	
	private Long screeningId;
	
	private Long assessmentTenantId;
	
	private Date bgTakenOn;
	
	private boolean isOldRecord;
	
	private Long tenantId;

	@CreationTimestamp
	private Date createdAt;
    
    private List<String> symptoms;
    
    private Long glucoseLogId;
    
    private Boolean isBeforeDiabeticDiagnosis;

	public GlucoseLogDTO(String glucoseType, Double glucoseValue, Date lastMealTime, Date glucoseDateTime,
							String glucoseUnit) {
		this.glucoseType = glucoseType;
		this.glucoseValue = glucoseValue;
		this.lastMealTime = lastMealTime;
		this.glucoseDateTime = glucoseDateTime;
		this.glucoseUnit = glucoseUnit;
	}

	public GlucoseLogDTO(String glucoseType, Double glucoseValue, String glucoseUnit) {
		this.glucoseType = glucoseType;
		this.glucoseValue = glucoseValue;
		this.glucoseUnit = glucoseUnit;
	}

	public GlucoseLogDTO() {
	}

	public GlucoseLogDTO(Long id, Double hba1c, String hba1cUnit, String glucoseType, Double glucoseValue,
			Date glucoseDateTime, Date hba1cDateTime, String glucoseUnit, Date createdAt) {
		this.id = id;
		this.hba1c = hba1c;
		this.hba1cUnit = hba1cUnit;
		this.glucoseType = glucoseType;
		this.glucoseValue = glucoseValue;
		this.glucoseDateTime = glucoseDateTime;
		this.hba1cDateTime = hba1cDateTime;
		this.glucoseUnit = glucoseUnit;
		this.createdAt = createdAt;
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
package com.mdtlabs.coreplatform.common.model.entity.spice;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.TenantBaseEntity;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

@Data
@Entity
@Table(name = TableConstants.TABLE_PATIENT_ASSESSMENT)
public class PatientAssessment extends TenantBaseEntity {

	private static final long serialVersionUID = 1L;

	@Column(name = FieldConstants.BP_LOG_ID)
	private Long bpLogId;

	@Column(name = FieldConstants.GLUCOSE_LOG_ID)
	private Long glucoseLogId;

    @Column(name = FieldConstants.TYPE)
    private String type;

	@Column(name = FieldConstants.PATIENT_TRACK_ID)
	private Long patientTrackId;

	@Column(name = FieldConstants.ASSESSMENT_TENANT_ID)
	private Long assessmentTenantId;
	
	@Column(name = FieldConstants.MENTAL_HEALTH_ID)
	private Long mentalHealthId;
	
	public PatientAssessment() {
	}

    public PatientAssessment(Long bpLogId, Long glucoseLogId, String type, Long tenantId, Long patientTrackId, Long assessmentTenantId, Long mentalHealthId) {
        super();
        this.bpLogId = bpLogId;
        this.glucoseLogId = glucoseLogId;
        this.type = type;
        this.tenantId = tenantId;
        this.patientTrackId = patientTrackId;
		this.assessmentTenantId = assessmentTenantId;
        this.mentalHealthId = mentalHealthId;	
	}

}

package com.mdtlabs.coreplatform.common.model.entity.spice;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.TenantBaseEntity;

import lombok.Data;

@Data
@Entity
@Table(name = TableConstants.TABLE_PATIENT_PSYOCOLOGY)
public class PatientPsychology extends TenantBaseEntity {

	private static final long serialVersionUID = 1L;

	@Column(name = FieldConstants.PATIENT_TRACK_ID)
    private Long patientTrackId;

    @Column(name = FieldConstants.PATIENT_VISIT_ID)
    private Long patientVisitId;

    @Column(name = FieldConstants.REFERRED_BY)
    private Long referredBy;

    @Column(name = FieldConstants.REFERRED_DATE)
    private Date referredDate;

    @Column(name = FieldConstants.ASSESSED_BY)
    private Long assessedBy;

    @Column(name = FieldConstants.ASSESSED_DATE)
    private Date assessedDate;

	@Column(name = FieldConstants.CLINICIAN_NOTE)
	private String clinicianNote;
	
    @Column(name = FieldConstants.COUNSELOR_ASSESSMENT)
    private String counselorAssessment;
    
    @Column(name = FieldConstants.IS_VIEWED)
    private boolean isViewed;

}

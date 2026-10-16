package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.audit.RestrictAudit;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * This class is an Entity for patient status which contains necessary fields.
 * </p>
 *
 * <p>
 * Workflow-state projection of FHIR encounters that churns on every visit; deliberately excluded
 * from audit as clinical history lives in FHIR (UHIS-2977).
 * </p>
 *
 * @author Denisha J created on Mar 06, 2025
 */
@RestrictAudit
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = TableConstants.TABLE_PATIENT_STATUS)
public class PatientStatus extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = FieldConstants.PATIENT_ID)
    private String patientId;

    @Column(name = FieldConstants.MEMBER_ID)
    private String memberId;

    @Column(name = FieldConstants.PATIENT_STATUS)
    private String patientStatus;

    @Column(name = FieldConstants.ENCOUNTER_TYPE)
    private String encounterType;

    @Column(name = FieldConstants.ENCOUNTER_NAME)
    private String encounterName;

    @Column(name = FieldConstants.TYPE)
    private String type;

    @Column(name = FieldConstants.REASONS, columnDefinition = "varchar[]")
    private List<String> referredReasons = new ArrayList<>();

}

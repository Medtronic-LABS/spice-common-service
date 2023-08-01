package com.mdtlabs.coreplatform.common.model.entity.spice;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.TenantBaseEntity;
import com.vladmihalcea.hibernate.type.array.ListArrayType;
import lombok.Data;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * This class is an Entity for manipulation patient pregnancy details.
 * 
 * @author Niraimathi S created on Feb 07, 2023
 *
 */
@Data
@Entity
@Table(name = TableConstants.TABLE_PATIENT_PREGNANCY_DETAILS)
@TypeDef(name = Constants.LIST_ARRAY, typeClass = ListArrayType.class)
public class PatientPregnancyDetails extends TenantBaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = FieldConstants.PREGNANCY_FETUSES_NUMBER)
    private Integer pregnancyFetusesNumber;

    @Column(name = FieldConstants.GRAVIDA)
    private Integer gravida;

    @Column(name = FieldConstants.PARITY)
    private Integer parity;

    @Column(name = FieldConstants.TEMPERATURE)
    private Double temperature;

    @Column(name = FieldConstants.LAST_MENSTRUAL_PERIOD_DATE)
    private Date lastMenstrualPeriodDate;

    @Column(name = FieldConstants.ESTIMATED_DELIVERY_DATE)
    private Date estimatedDeliveryDate;

    @Column(name = FieldConstants.IS_ON_TREATMENT)
    private Boolean isOnTreatment;

    @Column(name = FieldConstants.DIAGNOSIS_TIME)
    private Date diagnosisTime;

    @Column(name = FieldConstants.DIAGNOSIS, columnDefinition = Constants.COLUMN_DEFINITION_VARCHAR)
    @Type(type = Constants.LIST_ARRAY)
    private List<String> diagnosis;

    @Column(name = FieldConstants.NEONATAL_OUTCOMES)
    private String neonatalOutcomes;

    @Column(name = FieldConstants.MATERNAL_OUTCOMES)
    private String maternalOutcomes;

    @Column(name = FieldConstants.ATTENDED_ANC_CLINIC)
    private Boolean attendedAncClinic;

    @Column(name = FieldConstants.ACTUAL_DELIVERY_DATE)
    private Date actualDeliveryDate;

    @Column(name = FieldConstants.IS_INTERESTED_TO_ENROLL)
    private Boolean isInterestedToEnroll;

    @Column(name = FieldConstants.IS_IPT_DRUG_PROVIDED)
    private Boolean isIptDrugProvided;

    @Column(name = FieldConstants.IS_IRON_FOLATE_PROVIDED)
    private Boolean isIronFolateProvided;

    @Column(name = FieldConstants.IS_MOSQUITO_NET_PROVIDED)
    private Boolean isMosquitoNetProvided;

    @Column(name = FieldConstants.IS_LATEST)
    private Boolean isLatest;

    @Column(name = FieldConstants.IS_INITIAL_REVIEW)
    private Boolean isInitialReview;

    @Column(name = FieldConstants.IS_DANGER_SYMPTOM)
    private Boolean isDangerSymptom;

    @NotNull
    @Column(name = FieldConstants.PATIENT_TRACK_ID)
    private Long patientTrackId;
    
	@Column(name = FieldConstants.CONFIRM_DIAGNOSIS, columnDefinition = "varchar[]")
	@Type(type = "list-array")
	private List<String> confirmDiagnosis;
}

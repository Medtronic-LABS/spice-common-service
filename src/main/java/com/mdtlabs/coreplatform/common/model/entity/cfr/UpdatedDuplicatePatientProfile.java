package com.mdtlabs.coreplatform.common.model.entity.cfr;

import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import org.apache.commons.lang.StringUtils;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;
import com.vladmihalcea.hibernate.type.array.ListArrayType;

import lombok.Data;

/**
 * <p>
 * Updated Duplicate patient profile entity class used to store updated duplicate patient profiles.
 * </p>
 *
 * @author Niraimathi S
 *
 */
@Data
@Entity
@Table(name = TableConstants.UPDATED_PATIENT_PROFILE)
@TypeDef(name = "list-array", typeClass = ListArrayType.class)
public class UpdatedDuplicatePatientProfile extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = FieldConstants.NATIONAL_ID)
    private String nationalId;

    @Column(name = FieldConstants.FIRST_NAME)
    private String firstName;

    @Column(name = FieldConstants.MIDDLE_NAME)
    private String middleName;

    @Column(name = FieldConstants.LAST_NAME)
    private String lastName;

    @Column(name = FieldConstants.AGE)
    private Integer age;

    @Column(name = FieldConstants.GENDER)
    private String gender;

    @Column(name = FieldConstants.PHONE_NUMBER)
    private String phoneNumber;

    @Column(name = FieldConstants.PHONE_NUMBER_CATEGORY)
    private String phoneNumberCategory;

    @Column(name = FieldConstants.VILLAGE)
    private String village;

    @Column(name = FieldConstants.LANDMARK)
    private String landmark;

    @Column(name = FieldConstants.SUB_COUNTY_ID)
    private Long subCountyId;

    @Column(name = FieldConstants.CONFIRM_DIAGNOSIS, columnDefinition = "varchar[]")
    @Type(type = "list-array")
    private List<String> confirmDiagnosis;

    @Column(name = FieldConstants.MAIN_PATIENT_TRACK_ID)
    private Long primaryPatientTrackId;

    @Column(name = FieldConstants.SUSPECTED_PATIENT_TRACK_ID)
    private Long suspectedPatientTrackId;

    public void setFirstName(String firstName) {
        this.firstName = firstName.toUpperCase();
    }

    public void setLastName(String lastName) {
        this.lastName = lastName.toUpperCase();
    }

    public void setMiddleName(String middleName) {
        this.middleName = StringUtils.isNotBlank(middleName) ? middleName.toUpperCase() : middleName;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = nationalId.toUpperCase();
    }
}

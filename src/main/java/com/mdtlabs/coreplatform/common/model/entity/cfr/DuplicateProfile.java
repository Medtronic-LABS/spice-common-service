package com.mdtlabs.coreplatform.common.model.entity.cfr;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import lombok.Data;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;

/**
 * <p>
 * Duplicate profile entity class used to store duplicate patient profiles.
 * </p>
 *
 * @author Gopinath R
 */
@Entity
@Table(name = TableConstants.TABLE_DUBLICATE_PROFILE)
@Data
public class DuplicateProfile extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = FieldConstants.PATIENT_TRACK_ID)
    private Long patientTrackId;

    @Column(name = FieldConstants.SITE_ID)
    private Long siteId;

    @Column(name = FieldConstants.PROFILE_ORDER)
    private Long profileOrder;

    @Column(name = FieldConstants.GROUP_ID)
    private Long groupId;

    @Column(name = FieldConstants.IS_MERGED)
    private Boolean isMerged;

    @Column(name = FieldConstants.IS_UNSURE_RECORD)
    private Boolean isUnsureRecord;

    @Column(name = FieldConstants.IS_DIFFERENT_PROFILE)
    private Boolean isDifferentProfile;

}

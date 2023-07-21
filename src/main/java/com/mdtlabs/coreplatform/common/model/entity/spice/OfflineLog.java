package com.mdtlabs.coreplatform.common.model.entity.spice;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.dto.spice.AssessmentDTO;
import com.mdtlabs.coreplatform.common.model.entity.TenantBaseEntity;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;

import lombok.Data;

@Data
@Entity
@Table(name = TableConstants.TABLE_OFFLINE_LOG)
@TypeDef(name = "jsonb", typeClass = JsonBinaryType.class)
public class OfflineLog extends TenantBaseEntity {

    @Column(name = FieldConstants.COUNTRY_ID)
    private long countryId;

    @Column(name = FieldConstants.SITE_ID)
    private long siteId;

    @Column(name = FieldConstants.LOGGED_DATE_TIME)
    private Date loggedDateTime;

    @Column(name = FieldConstants.STATUS)
    private String status;

    @Column(name = FieldConstants.TYPE)
    private String type;

    @Column(name = FieldConstants.MESSAGE)
    private String message;

    @Column(name = FieldConstants.DETAILS, columnDefinition = "jsonb")
    @Type(type = "jsonb")
    private AssessmentDTO details;

    @Column(name = FieldConstants.APP_VERSION)
    private String appVersion;

    @Column(name = FieldConstants.PATIENT_TRACK_ID)
    private Long patientTrackId;
}

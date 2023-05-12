package com.mdtlabs.coreplatform.common.model.entity.cfr;


import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.mdtlabs.coreplatform.common.constants.cfr.CfrDbConstants;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.model.entity.Site;

/**
 * <p>
 * Site report log entity class used to store site report details.
 * </p>
 *
 * @author Vishwaeaswaran M
 */
@Data
@Entity
@Table(name = CfrDbConstants.TABLE_SITE_REPORT_LOG)
public class SiteReportLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = FieldConstants.ID, nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = FieldConstants.KEY)
    private String key;

    @Column(name = CfrDbConstants.COLUMN_REPORT_TYPE)
    private String reportType;

    @ManyToOne
    @JoinColumn(name = CfrDbConstants.COLUMN_SITE_ID)
    private Site site;

    @Column(name = CfrDbConstants.COLUMN_JOB_STATUS)
    private String jobStatus;
    @Column(name = FieldConstants.CREATED_AT, columnDefinition = Constants.TIMESTAMP, nullable = false,
            updatable = false)
    @CreationTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    @Column(name = FieldConstants.UPDATED_AT, columnDefinition = Constants.TIMESTAMP)
    @UpdateTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;

    @Column(name = FieldConstants.IS_DELETED)
    private Boolean isDeleted;

    @Column(name = CfrDbConstants.MESSAGE)
    private String message;

    @Column(name = CfrDbConstants.KHIS_STATUS)
    private String khisStatus;

    @Column(name = CfrDbConstants.KHIS_MESSAGE)
    private String khisMessage;

    @Column(name = FieldConstants.CREATED_BY, updatable = false, nullable = false)
    private Long createdBy = getUserValue();

    @Column(name = FieldConstants.UPDATED_BY, nullable = true)
    private Long updatedBy = getUserValue();
    @JsonIgnore
    public long getUserValue() {
        if (null != UserContextHolder.getUserDto()) {
            return UserContextHolder.getUserDto().getId();
        }
        return Constants.ZERO;
    }
    @PrePersist
    @PreUpdate
    public void prePersistAndUpdate() {
        if (!Objects.isNull(UserContextHolder.getUserDto())) {
            this.updatedBy = UserContextHolder.getUserDto().getId();
        }
    }

}

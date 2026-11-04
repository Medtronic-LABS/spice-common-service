package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import java.io.Serializable;
import java.util.Date;

import com.mdtlabs.coreplatform.commonservice.common.audit.RestrictAudit;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Append-only trail of device binding events (UHIS-3229). No foreign keys, so rejected attempts for
 * unknown users can be recorded and rows outlive user/mapping changes.
 */
@RestrictAudit
@Data
@Entity
@Table(name = "device_mapping_audit")
public class DeviceMappingAudit implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "device_id", length = 128)
    private String deviceId;

    @Column(name = "action", nullable = false, length = 50)
    private String action;

    @Column(name = "performed_by", length = 100)
    private String performedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Date createdAt;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = new Date();
        }
    }
}

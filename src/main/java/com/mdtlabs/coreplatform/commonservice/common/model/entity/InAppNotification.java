package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import java.util.Map;

import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.Type;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * This is entity class for InAppNotification.
 *
 * @author Dhanalakshmi M Created on April 02, 2025.
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = TableConstants.TABLE_INAPPNOTIFICATION)
public class InAppNotification extends BaseEntity {

    @Column(name = FieldConstants.FORM_DATA_ID)
    private String formDataId;

    @Type(value = JsonBinaryType.class)
    @Column(name = FieldConstants.FORM_DATA, columnDefinition = "jsonb")
    private Map<String, Object> formData;

    @Column(name = FieldConstants.FORM_TYPE)
    private String formType;

    @Column(name = FieldConstants.USER_ID)
    private Long userId;

    @Column(name = FieldConstants.IS_VIEWED, nullable = false)
    private boolean isViewed;

}

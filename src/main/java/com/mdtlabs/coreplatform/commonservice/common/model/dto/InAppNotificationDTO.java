package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;

import java.util.Map;

/**
 * <p>
 *    This is a DTO class for InappNotification Details.
 * </p>
 *
 * @author Dhanalakshmi Muniyan Created on April 02, 2025.
 */
@Data
public class InAppNotificationDTO {

    private Long id;

    private String formDataId;

    private Map<String, Object> formData;

    private String formType;

    private Long userId;

    private boolean isViewed;
}

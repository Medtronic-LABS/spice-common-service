package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;

/**
 * Request body for the device whitelist admin API (UHIS-3229). {@code deviceId} and
 * {@code description} are used when adding; {@code active} when enabling / disabling.
 */
@Data
public class DeviceWhitelistRequestDTO {

    private String deviceId;

    private String description;

    private Boolean active;
}

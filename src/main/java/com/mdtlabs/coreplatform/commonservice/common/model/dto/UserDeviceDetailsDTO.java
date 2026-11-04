package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The device a user is currently registered on, as returned by the device lookup API (UHIS-3229).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDeviceDetailsDTO {

    private String name;

    private String model;

    private String type;

    private String deviceId;
}

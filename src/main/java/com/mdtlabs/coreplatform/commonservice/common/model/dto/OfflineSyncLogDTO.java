package com.mdtlabs.coreplatform.commonservice.common.model.dto;
import java.util.Date;
import java.util.Map;

import lombok.Data;

@Data
public class OfflineSyncLogDTO {

    private Long id;

    private Map<String, Object> requestData;

    private String appVersion;

    private String status;

    private String errorMessage;

    private Date lastSyncTime;

    private String deviceId;

    private Map<String, Object> responseData;

    private String methodName;

    private String syncMode;

}
package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * JSON envelope returned by admin-service {@code ApiResponse} endpoints (success, message, data, …).
 * Feign clients must use this type when the remote controller returns {@code ApiResponse&lt;T&gt;} rather than a raw body.
 *
 * @param <T> type of the {@code data} payload
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AdminServiceApiResponse<T> {

    private Boolean success;
    private String message;
    private T data;
    private Long totalCount;
    private Integer statusCode;
}

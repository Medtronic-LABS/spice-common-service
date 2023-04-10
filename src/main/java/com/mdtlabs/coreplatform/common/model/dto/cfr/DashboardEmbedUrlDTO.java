package com.mdtlabs.coreplatform.common.model.dto.cfr;

import lombok.Data;

/**
 * <p>
 *     Data transfer object for Quicksight dashboard url details.
 * </p>
 *
 * @author Vishwaeaswaran M.
 */
@Data
public class DashboardEmbedUrlDTO {

    private String embedUrl;
    private Integer status;
    private String requestId;
}

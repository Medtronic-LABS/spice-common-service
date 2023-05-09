package com.mdtlabs.coreplatform.common.model.dto.cfr;

import lombok.Data;

/**
 * <p>
 * Data transfer object for report list details.
 * </p>
 *
 * @author Vishwaeaswaran M.
 */
@Data
public class ReportListDTO {

    private Long id;
    private String key;
    private String khisStatus;
    private String khisMessage;
}

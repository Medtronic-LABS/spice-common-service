package com.mdtlabs.coreplatform.common.model.dto.cfr;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

/**
 * <p>
 * Data transfer object for the SiteReportLog entity.
 * </p>
 *
 * @author Vishwaeaswaran M
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SiteReportLogDTO {

    private Long id;
    private String key;
    private String khisStatus;
    private String khisMessage;

    public SiteReportLogDTO(Long id, String key) {
        this.id = id;
        this.key = key;
    }
}

package com.mdtlabs.coreplatform.common.model.dto.cfr;

import lombok.Data;

/**
 * <p>
 * Data transfer object class for Site entity.
 * </p>
 *
 * @author Vishwaeaswaran M.
 */
@Data
public class SiteDTO {
    private Long id;
    private String name;
    private Long tenantId;
    private String phoneNumber;
    private String city;
}

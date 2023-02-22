package com.mdtlabs.coreplatform.common.model.dto.cfr;

import lombok.Data;

/**
 * <p>
 * Data transfer object class for Country entity.
 * </p>
 *
 * @author Vishwaeaswaran M.
 */
@Data
public class CountryListDTO {

    private long id;
    private String name;
    private int siteCount;
}

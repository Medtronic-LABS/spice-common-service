package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

/**
 * <p>
 * This class is an DTO class for Qualipharm commodity.
 * </p>
 */
@Data
public class QualipharmCommodityDTO {

    private String id;

    private String prescription_id;

    private String name;

    private String dose;

    private String notes;

    private long quantity;

    private long duration;

}

package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.util.List;
import java.util.Map;


/**
 * <p>
 * This class is an DTO class for Program entity.
 * </p>
 */
@Data
public class QualipharmPrescriptionDTO {

    private String id;

    private String notes;

    private String date;

    private Map<String, Object> patient;

    private List<QualipharmCommodityDTO> commodities;

    private Map<String, Object> facility;

}

package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import lombok.Data;

/**
 * <p>
 * This is a DTO class for MetaData DTO.
 * </p>
 *
 * @author Nandhakumar Created on Apr 05, 2024.
 */
@Data
public class MetaDataDTO implements Serializable {

    private Long id;

    private String name;

    private String type;

    private String category;

    private String diseaseType;

    private Integer displayOrder;

    private String formInput;

    private String value;

    private List<DiseaseConditionDTO> diseaseCondition = new ArrayList<>();

}
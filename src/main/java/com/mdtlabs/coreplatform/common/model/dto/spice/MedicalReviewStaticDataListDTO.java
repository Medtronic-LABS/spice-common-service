package com.mdtlabs.coreplatform.common.model.dto.spice;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

/**
 * <p>
 * This class is an DTO class contains fields for medical review static data.
 * </p>
 * 
 * @author Niraimathi S created on Feb 17, 2023
 *
 */
@Data
@JsonInclude(Include.NON_NULL)
public class MedicalReviewStaticDataListDTO {
    public MedicalReviewStaticDataListDTO(Long id) {
        super();
        this.id = id;
    }
    
    public MedicalReviewStaticDataListDTO() {
    }
    
    private Long id;
    
    private String name;
    
    private Integer displayOrder;
    
    private String cultureValue;

    private String type;
}

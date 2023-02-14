package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

import lombok.Data;

/**
 * This class is an Data transfer Object for List of Objects.
 * 
 * @author Niraimathi S created on Feb 07, 2023
 *
 */
@Data
public class ResponseListDTO {
    
    private Object data;
    
    private Long totalCount;
    
    public List<Object> getData() {
        return (List<Object>) data;
    }

    public ResponseListDTO(Object data, Long totalCount) {
        this.data = data;
        this.totalCount = totalCount;
    }

    public ResponseListDTO() {
        
    }

    

    


}

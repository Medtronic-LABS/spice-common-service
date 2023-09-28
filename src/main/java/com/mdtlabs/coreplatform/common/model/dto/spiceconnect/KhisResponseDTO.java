package com.mdtlabs.coreplatform.common.model.dto.spiceconnect;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class KhisResponseDTO {

    public KhisResponseDTO(){

    }
    
    private String dataElement;
    private String period;
    private String orgUnit;
    private String categoryOptionCombo;
    private int value;

}

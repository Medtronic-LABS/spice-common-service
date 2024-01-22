package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;

@Data
public class ContextsDTO {
    
    private UserDTO userDetail;

    private Object tenants;

    public ContextsDTO(UserDTO userDetail, Object tenants) {
        this.userDetail = userDetail;
        this.tenants = tenants;
    }

    
}

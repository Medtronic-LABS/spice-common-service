package com.mdtlabs.coreplatform.common.model.dto;

import lombok.Data;

/**
 * Data transfer object for the Auth Organization details.
 *
 * @author Gopinath.
 */
@Data
public class AuthOrganizationDTO {
    
    private Long id;

    private String name;
    
    private Long formDataId;
}

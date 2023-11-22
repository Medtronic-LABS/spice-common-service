package com.mdtlabs.coreplatform.common.model.dto.cfr;

import lombok.Data;

/**
 * <p>
 * Data transfer object class for User entity.
 * </p>
 *
 * @author Vishwaeaswaran M.
 */
@Data
public class CfrUserDTO {

    private Long id;
    private String firstName;
    private String lastName;
    private String username;
    private Long countryId;
    private Long tenantId;
    private String countryCode;
}

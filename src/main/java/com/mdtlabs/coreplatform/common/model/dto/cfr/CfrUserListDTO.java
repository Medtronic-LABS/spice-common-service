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
public class CfrUserListDTO {

    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private Boolean isAssigned;
    private Boolean isQuicksightSpiceUser;
    private Boolean isQuicksightTcUser;
    private Boolean isEmrUserSiteAdmin;
    private String applicationName;
    private String orgName;
    private Long parentOrganization;
}

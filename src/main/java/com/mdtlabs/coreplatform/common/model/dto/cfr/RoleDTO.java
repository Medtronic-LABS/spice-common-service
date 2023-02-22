package com.mdtlabs.coreplatform.common.model.dto.cfr;

import java.util.Date;

import lombok.Data;

/**
 * <p>
 * Data transfer object class for Role entity.
 * </p>
 *
 * @author Vishwaeaswaran M.
 */

@Data
public class RoleDTO {

    private Long id;
    private String name;
    private Date createdAt;
    private Date updatedAt;
}

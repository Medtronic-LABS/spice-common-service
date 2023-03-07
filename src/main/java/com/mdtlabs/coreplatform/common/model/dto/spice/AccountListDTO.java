package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

/**
 * This is a DTO class for account entity.
 * 
 * @author Niraimathi S
 *
 */
@Data
public class AccountListDTO {
    public AccountListDTO(long id, String name, Long tenantId) {
        super();
        this.id = id;
        this.name = name;
        this.tenantId = tenantId;
    }

    public AccountListDTO() {
        super();
    }

    private long id;
    private String name;
    private int OUCount;
    private int siteCount;
    private Long tenantId;
}

package com.mdtlabs.coreplatform.common.model.dto.cfr;

import java.util.Objects;

import lombok.Data;

/**
 * <p>
 * Data transfer object class for Site details.
 * </p>
 *
 * @author Vishwaeaswaran M.
 */
@Data
public class SiteListDTO {

    private Long id;
    private Long tenantId;
    private String name;
    private Boolean isAssigned;
    private Boolean isDefault;

    public void setIsAssigned(Boolean isAssigned) {
        if (Objects.isNull(isAssigned)) {
            this.isAssigned = false;
        } else {
            this.isAssigned = isAssigned;
        }
    }

    public void setIsDefault(Boolean isDefault) {
        if (Objects.isNull(isDefault)) {
            this.isDefault = false;
        } else {
            this.isDefault = isDefault;
        }
    }
}

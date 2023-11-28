package com.mdtlabs.coreplatform.common.listeners;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.TenantBaseEntity;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;

import java.util.Objects;

import javax.persistence.EntityNotFoundException;
import javax.persistence.PrePersist;
import javax.persistence.PreRemove;
import javax.persistence.PreUpdate;

/**
 * This class is for tenant entity listener
 * 
 * @author VigneshKumar created on Jun 30, 2022 
 *
 */
public class TenantEntityListener {

    @PrePersist
    @PreUpdate
    public void prePersistAndUpdate(Object object) {
        if(object instanceof TenantBaseEntity tenantBaseEntity){
            Long tenantId = Objects.isNull(tenantBaseEntity.getTenantId()) ? UserSelectedTenantContextHolder.get() : tenantBaseEntity.getTenantId();
            tenantBaseEntity.setTenantId(tenantId == Constants.LONG_ZERO ? null : tenantId);
        }
    }

    @PreRemove
    public void preRemove(Object object) {
        if (object instanceof TenantBaseEntity tenantBaseEntity
            && !Objects.equals(tenantBaseEntity.getTenantId(), UserSelectedTenantContextHolder.get())) {
            throw new EntityNotFoundException();
        }
    }
}
package com.mdtlabs.coreplatform.commonservice.common.listeners;

import java.util.Objects;

import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.TenantBaseEntity;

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
        if (object instanceof TenantBaseEntity tenantBaseEntity &&
                (!Objects.equals(tenantBaseEntity.getTenantId(), UserSelectedTenantContextHolder.get()))) {
            throw new EntityNotFoundException();
        }
    }
}
package com.mdtlabs.coreplatform.commonservice.common.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.DeviceMappingAudit;

/**
 * Repository for {@link DeviceMappingAudit} (UHIS-3229).
 */
@Repository
public interface DeviceMappingAuditRepository extends JpaRepository<DeviceMappingAudit, Long> {
}

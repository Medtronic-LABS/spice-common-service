package com.mdtlabs.coreplatform.commonservice.common.repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * <p>
 * Repository for the row-per-entity-change {@link AuditLog} table (UHIS-1526).
 * </p>
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

}

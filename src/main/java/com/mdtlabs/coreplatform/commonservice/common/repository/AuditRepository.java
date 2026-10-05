package com.mdtlabs.coreplatform.commonservice.common.repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Audit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * <p>
 * Repository for the legacy per-column {@link Audit} table. Retained while the old
 * {@code audit} table runs in parallel with the new {@code audit_log} table (UHIS-1526);
 * remove once the legacy table is retired.
 * </p>
 */
@Repository
public interface AuditRepository extends JpaRepository<Audit, Long> {

}

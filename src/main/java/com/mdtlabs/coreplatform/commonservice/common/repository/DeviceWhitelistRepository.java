package com.mdtlabs.coreplatform.commonservice.common.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.DeviceWhitelist;

/**
 * Repository for {@link DeviceWhitelist} (UHIS-3229).
 */
@Repository
public interface DeviceWhitelistRepository extends JpaRepository<DeviceWhitelist, Long> {

    boolean existsByDeviceIdIgnoreCaseAndActiveTrue(String deviceId);

    boolean existsByDeviceIdIgnoreCase(String deviceId);

    /**
     * Lists whitelist rows, optionally filtered by active flag and a case-insensitive match on the
     * device id or description. Null filters are ignored.
     */
    @Query("SELECT w FROM DeviceWhitelist w WHERE (:active IS NULL OR w.active = :active) "
            + "AND (:search IS NULL OR LOWER(w.deviceId) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(w.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<DeviceWhitelist> search(@Param("active") Boolean active, @Param("search") String search,
                                 Pageable pageable);
}

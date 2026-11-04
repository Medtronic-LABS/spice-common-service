package com.mdtlabs.coreplatform.commonservice.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.DeviceDetails;

/**
 * Device binding lookups over {@code device_details} (UHIS-3229). A user is bound to the device of
 * their active, non-deleted row(s).
 */
@Repository
public interface DeviceDetailsBindingRepository extends JpaRepository<DeviceDetails, Long> {

    List<DeviceDetails> findByUserIdAndIsActiveTrueAndIsDeletedFalse(Long userId);

    List<DeviceDetails> findByDeviceIdIgnoreCaseAndIsActiveTrueAndIsDeletedFalse(String deviceId);

    /**
     * Marks every active row of the user inactive.
     *
     * @return the number of rows deactivated
     */
    @Modifying
    @Query("UPDATE DeviceDetails d SET d.isActive = false, d.updatedAt = CURRENT_TIMESTAMP "
            + "WHERE d.userId = :userId AND d.isActive = true AND d.isDeleted = false")
    int deactivateActiveByUserId(@Param("userId") Long userId);
}

package com.mdtlabs.coreplatform.commonservice.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;


/**
 * This interface represents a repository for managing {@link HealthFacility} entities.
 * It extends {@link JpaRepository} to provide CRUD operations and custom queries.
 *
 * @author Vishwaeaswaran M created at 3 Oct 2024.
 */
@Repository(value = "healthFacilityRepo")
public interface HealthFacilityRepository extends JpaRepository<HealthFacility, Long> {

    /**
     * Finds a single {@link HealthFacility} entity by tenantId, ensuring it is not deleted and is active.
     * EntityGraph loads clinicalWorkflows because AppTypeConfiguration reads them after this lookup
     * and clinicalWorkflows is LAZY.
     *
     * @param tenantId The unique identifier of the tenant.
     * @return The {@link HealthFacility} entity that matches the given criteria, or {@code null} if no such entity
     * exists.
     */
    @EntityGraph(attributePaths = {"clinicalWorkflows"})
    HealthFacility findByTenantIdAndIsDeletedFalseAndIsActiveTrue(Long tenantId);

    /**
     * Finds active {@link HealthFacility} entities of a given type linked to any of the given chiefdom
     * (upazila) ids — used to resolve the Upazila Health Complex for chiefdom-scoped roles (e.g. HE) that
     * have no direct tenant/facility link.
     *
     * @param chiefdomIds The chiefdom ids to match.
     * @param type The facility type to match, e.g. {@code Constants.UPAZILA_HEALTH_COMPLEX}.
     * @return Matching, non-deleted, active {@link HealthFacility} entities.
     */
    @EntityGraph(attributePaths = {"clinicalWorkflows"})
    List<HealthFacility> findByChiefdomIdInAndTypeAndIsDeletedFalseAndIsActiveTrue(List<Long> chiefdomIds,
            String type);
}

package com.mdtlabs.coreplatform.commonservice.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;

@Repository(value = "organizationRepo")
public interface OrganizationRepository extends JpaRepository<Organization, Long> {

    List<Organization> findByIsDeletedFalseAndIsActiveTrue();
    
}

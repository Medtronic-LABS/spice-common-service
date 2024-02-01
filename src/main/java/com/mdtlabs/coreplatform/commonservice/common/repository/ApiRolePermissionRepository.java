package com.mdtlabs.coreplatform.commonservice.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.ApiRolePermission;

@Repository
public interface ApiRolePermissionRepository extends JpaRepository<ApiRolePermission, Long> {

    List<ApiRolePermission> findByServiceName(String serviceName);
    
}

package com.mdtlabs.coreplatform.commonservice.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.ApiRolePermission;

@Repository
public interface ApiRolePermissionRepository extends JpaRepository<ApiRolePermission, Long> {
    /**
     * This method is used to get api roles permission by service name
     *
     * @return List<ApiRolePermission> - list of ApiRolePermission entity
     */
    List<ApiRolePermission> findByServiceName(String serviceName);

    /**
     * This method is used to get api roles permission by service name and type
     *
     * @return List<ApiRolePermission> - list of ApiRolePermission entity
     */
    List<ApiRolePermission> findByServiceNameAndType(String serviceName, String type);
}

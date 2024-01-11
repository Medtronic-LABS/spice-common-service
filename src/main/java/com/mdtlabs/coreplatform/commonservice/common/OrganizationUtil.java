package com.mdtlabs.coreplatform.commonservice.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.BaseEntity;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.repository.OrganizationRepository;

@Component
public class OrganizationUtil {
    
    // @Autowired
    // private RedisTemplate<String, List<Organization>> redisTemplate;
    
    @Autowired
    public OrganizationRepository organizationRepository;
    
    private List<Organization> organizationList = new ArrayList<>();

    private Map<Long, List<Long>> parentChildTenantMap = new HashMap<>();

    public void initiateMap() {
        organizationList = organizationRepository.findByIsDeletedFalseAndIsActiveTrue();
        for (Organization organization : organizationList) {
            List<Long> childids =  getTenantIds(organization.getId());
            parentChildTenantMap.put(organization.getId(), childids);
        }
    }

    public List<Long> getTenantIds(Long parentId) {
        List<Long> childtenants =  filterTeanats(parentId);
        List<Long> tempTenantIds = childtenants;
        while (!tempTenantIds.isEmpty()) {
            tempTenantIds = filterTeanats(tempTenantIds);
            childtenants.addAll(tempTenantIds);
        }
        return childtenants;
    }

    public List<Long> filterTeanats(List<Long> parentIds) {
        List<Long> childs = new ArrayList<>();
        for (Long parentId : parentIds) {
            List<Long> filteredTenants = organizationList.stream()
                            .filter(org -> !Objects.isNull(org.getParentOrganizationId())
                                    && org.getParentOrganizationId().equals(parentId))
                            .map(BaseEntity::getId).toList();
            childs.addAll(filteredTenants);
        }
        return childs;
    }
    
    public List<Long> filterTeanats(Long parentId) {
        List<Organization> filteredTenants = organizationList.stream()
                        .filter(org -> !Objects.isNull(org.getParentOrganizationId())
                                && org.getParentOrganizationId().equals(parentId))
                        .toList();  
        return filteredTenants.stream().map(BaseEntity::getId).collect(Collectors.toList());
    } 

    public Map<Long, List<Long>> getParentChildTenantMap() {
        if (parentChildTenantMap.isEmpty()) {
            initiateMap();
        }
        return parentChildTenantMap;
    }
    
}

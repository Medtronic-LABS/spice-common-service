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

import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.BaseEntity;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.repository.OrganizationRepository;

@Component
public class OrganizationUtil {

    @Autowired
    private RedisTemplate<String, Map<Long, List<Long>>> redisTemplate;

    @Autowired
    public OrganizationRepository organizationRepository;

    private List<Organization> organizationList = new ArrayList<>();

    private Map<Long, List<Long>> parentChildTenantMap = new HashMap<>();

    public Map<Long, List<Long>> initiateMap() {
        Map<Long, List<Long>> childTenantMap = new HashMap<>();
        organizationList = organizationRepository.findByIsDeletedFalseAndIsActiveTrue();
        for (Organization organization : organizationList) {
            List<Long> childids = getTenantIds(organization.getId());
            childids.add(organization.getId());
            childTenantMap.put(organization.getId(), childids);
        }
        return childTenantMap;
    }

    public List<Long> getTenantIds(Long parentId) {
        List<Long> childtenants = filterTeanats(parentId);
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
        initiateRolesMap();
        return parentChildTenantMap;
    }

    /**
     * Initialze the roles map in redis
     * 
     * @return Map<String, List<String>>
     */
    private Map<Long, List<Long>> initiateRolesMap() {
        List<Map<Long, List<Long>>> roleListRedis = new ArrayList<>();
        try {
            roleListRedis = redisTemplate.opsForList()
                    .range(Constants.ORGANIZATION_REDIS_KEY, Constants.ZERO, Constants.ONE);

        } catch (Exception exception) {
            Logger.logError(exception.getMessage(), exception);
        }
        if (!Objects.isNull(roleListRedis)  && roleListRedis.isEmpty()) {
            roleListRedis = loadRedisData(roleListRedis);
        }
        parentChildTenantMap = roleListRedis.get(Constants.ZERO);
        return roleListRedis.get(Constants.ZERO);
    }

    /**
     * <p>
     * Loads organization data into redis.
     * </p>
     *
     * @param organizationListRedis - list of organization
     * @return List - list of organization
     */
    private List<Map<Long, List<Long>>> loadRedisData(List<Map<Long, List<Long>>> roleListRedis) {
        try {
            roleListRedis.clear();
            Map<Long, List<Long>> applicationRoles = initiateMap();
            redisTemplate.opsForList().leftPush("organization", applicationRoles);
            roleListRedis = redisTemplate.opsForList()
                    .range(Constants.ORGANIZATION_REDIS_KEY, Constants.ZERO, Constants.ONE);
        } catch (Exception exception) {
            Logger.logError(exception.getMessage(), exception);
        }
        return roleListRedis;
    }

}

package com.mdtlabs.coreplatform.common.aspects;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.exception.Validation;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.repository.OrganizationRepository;

/**
 * <p>
 * This class is the business logic implementation for validation annotation
 * used under @UserTenantValidation annotation.
 * </p>
 * 
 * @author VigneshKumar created on Feb 09, 2023
 */
@Aspect
@Component
public class UserTenantPermissionValidation {

    private ObjectMapper mapper = new ObjectMapper();
    
    @Autowired
    private RedisTemplate<String, List<Organization>> redisTemplate;
    
    @Autowired
    public OrganizationRepository organizationRepository;
    
    public List<Organization> organizationList = new ArrayList<>();
    
    public Map<String, Object> requestBody;

    @Before("@annotation(com.mdtlabs.coreplatform.common.annotations.UserTenantValidation)  && args(.., @RequestBody body)")
    public void validateAspect(JoinPoint joinPoint, final Object body) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                .getRequest();
        UserDTO user = UserContextHolder.getUserDto();
        if ((Constants.METHOD_POST.equalsIgnoreCase(request.getMethod())
                || Constants.METHOD_PUT.equalsIgnoreCase(request.getMethod())
                || Constants.METHOD_DELETE.equalsIgnoreCase(request.getMethod())
                || Constants.METHOD_PATCH.equalsIgnoreCase(request.getMethod()))
                && !user.getRoles().stream().anyMatch(role -> role.getName().equals(Constants.ROLE_SUPER_USER))
                && !user.getRoles().stream().anyMatch(role -> role.getName().equals(Constants.ROLE_SUPER_ADMIN))) {
            if (body.getClass().equals(ArrayList.class)) {
                List<Object> bodyList = mapper.convertValue(body, ArrayList.class);
                bodyList.stream().forEach(object -> {
                    requestBody = mapper.convertValue(object, Map.class);
                    validationCheck(requestBody, request);
                });
            } else {
                requestBody = mapper.convertValue(body, Map.class);
                validationCheck(requestBody, request);
            }
            requestBody.clear();

        }
    }

    /**
     * <p>
     * Validation check on id and tenant id.
     * </p>
     *
     * @param requestBody - input object
     * @param request - http servlet request
     */
    private void validationCheck(Map<String, Object> requestBody, HttpServletRequest request) {
        Logger.logInfo("====requestBody==="+requestBody);
        if (!requestBody.containsKey(Constants.TENANT_PARAMETER_NAME)) {
            throw new Validation(20006);
        }
        Set<Long> childIds = new HashSet<>();
        List<List<Organization>> organizationListRedis = redisTemplate.opsForList()
                .range(Constants.ORGANIZATION_REDIS_KEY, Constants.ZERO, organizationList.size());
        if (organizationListRedis.isEmpty()) {
            organizationListRedis = loadRedisData(organizationListRedis);
        }
        getChildOrganizations(UserContextHolder.getUserDto().getTenantId(), childIds, organizationListRedis);
        Logger.logInfo("========="+ childIds);
        if(childIds.stream().noneMatch(id -> requestBody.get(Constants.TENANT_PARAMETER_NAME).equals(id))) {
            throw new Validation(20005);
        }
        if(!childIds.contains(requestBody.get(Constants.TENANT_PARAMETER_NAME))) {
            throw new Validation(20005);
        }
        // if (organizationListRedis.get(Constants.ZERO).stream()
        //         .noneMatch(org -> requestBody.get(Constants.TENANT_PARAMETER_NAME).equals(org.getId()))) {
        //     redisTemplate.delete(Constants.ORGANIZATION_REDIS_KEY);
        //     organizationListRedis = loadRedisData(organizationListRedis);
        // }
        // if(Constants.API_LIST.stream().anyMatch(api -> request.getRequestURI().contains(api))) {
        //     if (null != requestBody.get(Constants.ID) && !organizationListRedis.get(Constants.ZERO).stream()
        //             .anyMatch(org -> (requestBody.get(Constants.TENANT_PARAMETER_NAME).equals(org.getId())
        //                     && requestBody.get(Constants.ID).equals(org.getFormDataId())))) {
        //         throw new Validation(20005);
        //     } else if (null == requestBody.get(Constants.ID) && Constants.METHOD_POST.equalsIgnoreCase(request.getMethod())
        //             && !organizationListRedis.get(Constants.ZERO).stream()
        //             .anyMatch(org -> (requestBody.get(Constants.TENANT_PARAMETER_NAME).equals(org.getId())))) {
        //         throw new Validation(20005);
        //     }
        // } else {
        //     if (!organizationListRedis.get(Constants.ZERO).stream()
        //             .anyMatch(org -> (requestBody.get(Constants.TENANT_PARAMETER_NAME).equals(org.getId())))) {
        //         throw new Validation(20005);
        //     }
        // }
        childIds.clear();
    }

    /**
     * <p>
     * Loads organization data into redis.
     * </p>
     *
     * @param organizationListRedis - list of organization
     * @return List - list of organization
     */
    private List<List<Organization>> loadRedisData(List<List<Organization>> organizationListRedis) {
        organizationList.clear();
        organizationListRedis.clear();
        organizationList = organizationRepository.findByIsDeletedFalseAndIsActiveTrue();
        redisTemplate.opsForList().leftPush(Constants.ORGANIZATION_REDIS_KEY, organizationList);
        organizationListRedis = redisTemplate.opsForList()
                .range(Constants.ORGANIZATION_REDIS_KEY, Constants.ZERO, organizationList.size());
        return organizationListRedis;
    }
    
    /**
     * <p>
     * Gets child organizations from redis with tenant id.
     * </p>
     *
     * @param tenantId - tenant id
     * @param childIds - set of child ids
     * @param organizationListRedis - list of organization
     * @return Set - child organization id set
     */
    public Set<Long> getChildOrganizations(Long tenantId, Set<Long> childIds, List<List<Organization>> organizationListRedis) {
        String formName = organizationListRedis.get(Constants.ZERO).stream().filter(org -> org.getId().equals(tenantId))
                .toList().get(Constants.ZERO).getFormName();
        List<Organization> organizationList = organizationListRedis.get(Constants.ZERO);
        Set<Long> childOrgIds = new HashSet<>();

        if (formName.equalsIgnoreCase(Constants.COUNTRY)) {
            childOrgIds = getTenantIds(organizationList, tenantId);
            childIds.addAll(getTenantIds(organizationList, tenantId));
        }
        if (formName.equalsIgnoreCase(Constants.COUNTRY) || formName.equalsIgnoreCase(Constants.ACCOUNT)) {
            if (formName.equalsIgnoreCase(Constants.ACCOUNT)) {
                childOrgIds = getTenantIds(organizationList, tenantId);
                childIds.addAll(getTenantIds(organizationList, tenantId));
            } else {
                Set<Long> childs = new HashSet<>();
                for (Long childOrg : childOrgIds) {
                    Set<Long> ids = getTenantIds(organizationList, childOrg);
                    childs.addAll(ids);
                    childIds.addAll(ids);
                }
                childOrgIds = childs;
            }
        }
        if (formName.equalsIgnoreCase(Constants.COUNTRY) || formName.equalsIgnoreCase(Constants.ACCOUNT)
                || formName.equalsIgnoreCase(Constants.OPERATING_UNIT)) {
            if (formName.equalsIgnoreCase(Constants.OPERATING_UNIT)) {
                childOrgIds = getTenantIds(organizationList, tenantId);
                childIds.addAll(getTenantIds(organizationList, tenantId));
            } else {
                Set<Long> childs = new HashSet<>();
                for (Long childOrg : childOrgIds) {
                    Set<Long> ids = getTenantIds(organizationList, childOrg);
                    childs.addAll(ids);
                    childIds.addAll(ids);
                }
                childOrgIds = childs;
            }
        }
        childIds.add(tenantId);
        organizationList.clear();
        return childIds;
    }

    public Set<Long> getTenantIds(List<Organization> organizations, Long parentId) {
        List<Organization> filteredTenants = organizations.stream()
                        .filter(org -> !Objects.isNull(org.getParentOrganizationId())
                                && org.getParentOrganizationId().equals(parentId))
                        .toList();
        Set<Long> tenantIds = filteredTenants.stream().map(site -> site.getId()).collect(Collectors.toSet());

        return tenantIds;
    }



}
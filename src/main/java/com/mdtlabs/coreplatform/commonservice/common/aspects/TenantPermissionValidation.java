package com.mdtlabs.coreplatform.commonservice.common.aspects;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserTenantsContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.Validation;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * <p>
 * This class is the business logic implementation for validation annotation
 * used under @TenantValidation annotation.
 * </p>
 * 
 * @author Gopinath created on Aug 02, 2024
 */
@Slf4j
@Aspect
@Component
public class TenantPermissionValidation {

    /**
     * <p>
     * This is a Java aspect that validates the selected tenant ID and throws a validation exception if
     * it is null or not contained in the list of user tenants.
     * </p>
     *
     * @param joinPoint {@link JoinPoint} object represents the execution of a method in Spring AOP is given.
     * @param body      The `body` represents the request body of a REST API call is given
     */
    @Before("@annotation(com.mdtlabs.coreplatform.commonservice.common.annotations.TenantValidation)  && args(.., @RequestBody body)")
    public void validateAspect(JoinPoint joinPoint, final Object body) {
        UserContextDTO user = UserContextHolder.getUserDto();
        if (isPrivilegedUser(user)) {
            String username = Objects.nonNull(user) ? user.getUsername() : Constants.EMPTY;
            log.debug("TenantValidation bypassed for privileged/mobile user: {}", username);
            return;
        }
        Long selectedTenantId = UserSelectedTenantContextHolder.get();
        Long bodyTenantId = getTenantIdFromBody(body);
        List<Long> tenantList = UserTenantsContextHolder.get();
        Long effectiveTenantId = resolveEffectiveTenantId(selectedTenantId, bodyTenantId, tenantList);
        if (Objects.isNull(effectiveTenantId)) {
            throw new Validation(20006);
        }
        if (Objects.isNull(tenantList) || !tenantList.contains(effectiveTenantId)) {
            String username = Objects.nonNull(user) ? user.getUsername() : Constants.EMPTY;
            log.warn("Tenant validation failed for user: {} | Selected Tenant ID: {} | Body Tenant ID: {} | Effective Tenant ID: {} | Allowed Tenants: {}",
                    username, selectedTenantId, bodyTenantId, effectiveTenantId, truncatedForLog(tenantList));
            throw new Validation(20005);
        }
    }

    private boolean isPrivilegedUser(UserContextDTO user) {
        if (Objects.isNull(user)) {
            return false;
        }
        if (Boolean.TRUE.equals(user.getIsSuperUser())) {
            return true;
        }
        Set<String> privilegedRoles = Set.of(Constants.ROLE_SUPER_USER, Constants.ROLE_SUPER_ADMIN);
        return Objects.nonNull(user.getRoles()) && user.getRoles().stream()
                .anyMatch(role -> Objects.nonNull(role) && (privilegedRoles.contains(role.getName())
                        // Product/security-approved behavior: all MOBILE_APP_ROLES bypass @TenantValidation.
                        || Constants.MOBILE_APP_ROLES.stream().anyMatch(
                                mobileRole -> mobileRole.equalsIgnoreCase(role.getName()))));
    }

    private Long resolveEffectiveTenantId(Long selectedTenantId, Long bodyTenantId, List<Long> tenantList) {
        if (Objects.nonNull(selectedTenantId)
                && !Constants.LONG_ZERO.equals(selectedTenantId)
                && Objects.nonNull(tenantList)
                && tenantList.contains(selectedTenantId)) {
            return selectedTenantId;
        }
        if (Objects.nonNull(bodyTenantId)) {
            return bodyTenantId;
        }
        if (Objects.nonNull(selectedTenantId) && !Constants.LONG_ZERO.equals(selectedTenantId)) {
            return selectedTenantId;
        }
        return bodyTenantId;
    }

    /**
     * Caps the allowed-tenant list shown in the denial WARN at 20 entries so a user with hundreds of
     * tenants doesn't turn every denial into a single very long log line.
     */
    private static Object truncatedForLog(List<Long> tenantList) {
        if (Objects.isNull(tenantList) || tenantList.size() <= 20) {
            return tenantList;
        }
        return tenantList.subList(0, 20) + "...(" + tenantList.size() + " total)";
    }

    private Long getTenantIdFromBody(Object body) {
        Object tenantId;
        if (body instanceof Map<?, ?> bodyMap) {
            tenantId = bodyMap.get(Constants.TENANT_PARAMETER_NAME);
        } else {
            BeanWrapper beanWrapper = new BeanWrapperImpl(body);
            tenantId = beanWrapper.isReadableProperty(Constants.TENANT_PARAMETER_NAME)
                    ? beanWrapper.getPropertyValue(Constants.TENANT_PARAMETER_NAME)
                    : null;
        }
        if (tenantId instanceof Number number) {
            return number.longValue();
        }
        return null;
    }
}
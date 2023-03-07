package com.mdtlabs.coreplatform.common.aspects;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserTenantsContextHolder;
import com.mdtlabs.coreplatform.common.exception.Validation;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;

/**
 * <p>
 * This class is the business logic implementation for validation annotation
 * used under @TenantValidation annotation.
 * </p>
 * 
 * @author VigneshKumar created on Feb 09, 2023
 */
@Aspect
@Component
public class TenantPermissionValidation {
    
    private ObjectMapper mapper = new ObjectMapper();

    @Before("@annotation(com.mdtlabs.coreplatform.common.annotations.TenantValidation)  && args(.., @RequestBody body)")
    public void validateAspect(JoinPoint joinPoint, final Object body) {
        UserDTO user = UserContextHolder.getUserDto();
        Map<String, Object> requestBody = mapper.convertValue(body, Map.class);
        if(Objects.isNull(requestBody.get(Constants.TENANT_PARAMETER_NAME))) {
            throw new Validation(20006);
        }
        List<Long> tenantList = UserTenantsContextHolder.get();
        if (!user.getRoles().stream().anyMatch(role -> role.getName().equals(Constants.ROLE_SUPER_USER))
                && !user.getRoles().stream().anyMatch(role -> role.getName().equals(Constants.ROLE_SUPER_ADMIN))) {
            if (tenantList.stream()
                    .noneMatch(tenantId -> requestBody.get(Constants.TENANT_PARAMETER_NAME).equals(tenantId))) {
                throw new Validation(20005);
            }
        }

    }
}
package com.mdtlabs.coreplatform.common.aspects;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.servlet.http.HttpServletRequest;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserTenantsContextHolder;
import com.mdtlabs.coreplatform.common.exception.Validation;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;

/**
 * <p>
 * This class is the business logic implementation for validation annotation
 * used under @ApiValidation annotation.
 * </p>
 * 
 * @author VigneshKumar created on Feb 09, 2023
 */
@Aspect
@Component
public class ApiPermissionValidation {

    private ObjectMapper mapper = new ObjectMapper();

    @Before("@annotation(com.mdtlabs.coreplatform.common.annotations.ApiValidation)  && args(.., @RequestBody body)")
    public void validateAspect(JoinPoint joinPoint, final Object body) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                .getRequest();
        List<Long> userTenants = UserTenantsContextHolder.get();
        UserDTO user = UserContextHolder.getUserDto();
        if (Constants.METHOD_POST.equalsIgnoreCase(request.getMethod())
                || Constants.METHOD_PUT.equalsIgnoreCase(request.getMethod())
                || Constants.METHOD_DELETE.equalsIgnoreCase(request.getMethod())
                || Constants.METHOD_PATCH.equalsIgnoreCase(request.getMethod())
                        && !user.getRoles().stream().anyMatch(role -> role.getName().equals(Constants.ROLE_SUPER_USER))
                        && !user.getRoles().stream()
                                .anyMatch(role -> role.getName().equals(Constants.ROLE_SUPER_ADMIN))) {
          //  Map<String, Object> requestBody = mapper.convertValue(body, Map.class);
            //if (requestBody.containsKey(Constants.TENANT_PARAMETER_NAME)) {
                //if (!userTenants.contains(requestBody.get(Constants.TENANT_PARAMETER_NAME))) {
                    //throw new Validation(20005);
                //}
            //} else {
               // throw new Validation(20006);
            //}
        }
    }
}
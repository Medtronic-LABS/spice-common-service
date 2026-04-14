package com.mdtlabs.coreplatform.commonservice.common.aspects;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserTenantsContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.Validation;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.DeviceDetailsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import org.junit.jupiter.api.AfterEach;
import org.aspectj.lang.JoinPoint;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class TenantPermissionValidationTest {

    @InjectMocks
    private TenantPermissionValidation tenantPermissionValidation;

    @Mock
    private JoinPoint joinPoint;

    @AfterEach
    void tearDown() {
        UserSelectedTenantContextHolder.clear();
        UserTenantsContextHolder.clear();
        UserContextHolder.clear();
    }

    @Test
    void validateAspectWhereSelectedTenantIdIsNull() {
        //given
        UserSelectedTenantContextHolder.set(null);
        UserDTO userDTO =  new UserDTO();

        //then
        Assertions.assertThrows(Validation.class,
                () -> tenantPermissionValidation.validateAspect(joinPoint, userDTO));
    }

    @Test
    void validateAspectWhereSelectedTenantIdNotInTenantList() {
        //given
        UserSelectedTenantContextHolder.set(1L);
        UserTenantsContextHolder.set(List.of(2L, 3L, 4L));
        UserDTO userDTO = new UserDTO();

        //then
        Assertions.assertThrows(Validation.class,
                () -> tenantPermissionValidation.validateAspect(joinPoint, userDTO));
    }

    @Test
    void validateAspectWhereSelectedTenantIdInTenantList() {
        //given
        UserSelectedTenantContextHolder.set(1L);
        UserTenantsContextHolder.set(List.of(1L, 2L, 3L));
        UserDTO userDTO = new UserDTO();

        //then
        Assertions.assertDoesNotThrow(() -> tenantPermissionValidation.validateAspect(joinPoint, userDTO));
    }

    @Test
    void validateAspectSkipsForSuperUser() {
        //given
        UserSelectedTenantContextHolder.set(null);
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setIsSuperUser(true);
        UserContextHolder.setUserDto(userContextDTO);
        UserDTO userDTO = new UserDTO();

        //then
        Assertions.assertDoesNotThrow(() -> tenantPermissionValidation.validateAspect(joinPoint, userDTO));
        UserContextHolder.clear();
    }

    @Test
    void validateAspectSkipsForSuperUserRoleEvenWhenFlagIsFalse() {
        //given
        UserSelectedTenantContextHolder.set(null);
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setIsSuperUser(false);
        userContextDTO.setRoles(List.of(new Role(1L, "SUPER_USER")));
        UserContextHolder.setUserDto(userContextDTO);
        UserDTO userDTO = new UserDTO();

        //then
        Assertions.assertDoesNotThrow(() -> tenantPermissionValidation.validateAspect(joinPoint, userDTO));
        UserContextHolder.clear();
    }

    @Test
    void validateAspectUsesTenantIdFromBodyWhenSelectedTenantIsZero() {
        //given
        UserSelectedTenantContextHolder.set(Constants.LONG_ZERO);
        UserTenantsContextHolder.set(List.of(4L, 5L, 6L));
        DeviceDetailsDTO deviceDetailsDTO = new DeviceDetailsDTO();
        deviceDetailsDTO.setTenantId(4L);

        //then
        Assertions.assertDoesNotThrow(() -> tenantPermissionValidation.validateAspect(joinPoint, deviceDetailsDTO));
    }

    @Test
    void validateAspectUsesBodyTenantWhenSelectedTenantNotAllowed() {
        //given
        UserSelectedTenantContextHolder.set(2L);
        UserTenantsContextHolder.set(List.of(4L, 5L, 6L));
        DeviceDetailsDTO deviceDetailsDTO = new DeviceDetailsDTO();
        deviceDetailsDTO.setTenantId(4L);

        //then
        Assertions.assertDoesNotThrow(() -> tenantPermissionValidation.validateAspect(joinPoint, deviceDetailsDTO));
    }

    @ParameterizedTest
    @ValueSource(strings = {"PO", "FO", "SHASTIYA_KORMI"})
    void validateAspectSkipsForAllMobileAppRolesWhenTenantListIsEmpty(String mobileRole) {
        //given
        UserSelectedTenantContextHolder.set(2L);
        UserTenantsContextHolder.set(List.of());
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setIsSuperUser(false);
        userContextDTO.setRoles(List.of(new Role(38L, mobileRole)));
        UserContextHolder.setUserDto(userContextDTO);
        DeviceDetailsDTO deviceDetailsDTO = new DeviceDetailsDTO();

        //then
        Assertions.assertDoesNotThrow(() -> tenantPermissionValidation.validateAspect(joinPoint, deviceDetailsDTO));
    }
}
package com.mdtlabs.coreplatform.common;

import java.text.MessageFormat;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.mockStatic;

import org.mockito.MockedStatic;
import org.modelmapper.ModelMapper;

import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserTenantsContextHolder;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.entity.ApiRolePermission;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;
import com.mdtlabs.coreplatform.common.model.entity.TenantBaseEntity;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.model.entity.UserToken;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.util.CommonUtil;

/**
 * <p>
 *   This class has the common mock methods for static class.
 * </p>
 *
 * @author Divya S
 */
public class TestDataProvider {

    public static ModelMapper modelMapper = new ModelMapper();
    private static MockedStatic<CommonUtil> commonUtil;
    private static MockedStatic<UserSelectedTenantContextHolder> userSelectedTenantContextHolder;
    private static MockedStatic<UserTenantsContextHolder> userTenantsContextHolder;
    private static MockedStatic<UserContextHolder> userContextHolder;
    private static MockedStatic<MessageFormat> messageFormat;

    public static void init() {
        commonUtil = mockStatic(CommonUtil.class);
        userSelectedTenantContextHolder = mockStatic(UserSelectedTenantContextHolder.class);
        userTenantsContextHolder = mockStatic(UserTenantsContextHolder.class);
        userContextHolder = mockStatic(UserContextHolder.class);
        messageFormat = mockStatic(MessageFormat.class);
    }

    public static void getStaticMock() {
        UserDTO userDTO = TestDataProvider.getUserDTO();
        userDTO.setId(TestConstants.ONE);
        commonUtil.when(CommonUtil::getAuthToken).thenReturn("BearerTest");
        userSelectedTenantContextHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1L);
        userTenantsContextHolder.when(UserTenantsContextHolder::get).thenReturn(List.of(1L));
        userContextHolder.when(UserContextHolder::getUserDto).thenReturn(userDTO);
    }

    public static void getMessageValidatorMock() {
        messageFormat.when(() -> MessageFormat.format("Invalid token.", TestConstants.ARGUMENT, TestConstants.MESSAGE)).thenReturn("message");
        messageFormat.when(() -> MessageFormat.format("Invalid token.", TestConstants.ARGUMENT)).thenReturn("message");
    }

    public static void cleanUp() {
        commonUtil.close();
        userSelectedTenantContextHolder.close();
        userTenantsContextHolder.close();
        userContextHolder.close();
        messageFormat.close();
    }

    public static BaseEntity getBaseEntity() {
        BaseEntity baseEntity = new BaseEntity();
        return baseEntity;
    }

    public static TenantBaseEntity getTenantBaseEntity() {
        TenantBaseEntity tenantBaseEntity = new TenantBaseEntity();
        return tenantBaseEntity;
    }

    public static UserToken getUserToken() {
        UserToken usertoken = new UserToken();
        usertoken.setAuthToken(Constants.TOKEN);
        usertoken.setClient(Constants.CLIENT);
        usertoken.setUserId(TestConstants.ONE);
        return usertoken;
    }

    public static ApiRolePermission getApiRolePermission() {
        ApiRolePermission apiRolePermission = new ApiRolePermission();
        apiRolePermission.setId(TestConstants.ONE);
        apiRolePermission.setRoles(Constants.ROLE_ACCOUNT_ADMIN);
        return apiRolePermission;
    }

    public static UserDTO getUserDTO() {
        UserDTO userDTO = modelMapper.map(getUser(), UserDTO.class);
        return userDTO;
    }

    public static User getUser() {
        User user = new User();
        user.setId(TestConstants.ONE);
        user.setPhoneNumber(TestConstants.PHONE_NUMBER);
        user.setUsername(TestConstants.USER_NAME);
        user.setForgetPasswordCount(Constants.ONE);
        user.setForgetPasswordTime(new Date());
        user.setInvalidLoginAttempts(Constants.ONE);
        user.setTenantId(TestConstants.FIVE);
        return user;
    }

    public static BpLog getBpLog() {
        BpLog bpLog = new BpLog();
        bpLog.setId(1l);
        bpLog.setAssessmentTenantId(1l);
        bpLog.setPatientTrackId(1l);
        bpLog.setBpLogId(1l);
        bpLog.setTenantId(1l);
        bpLog.setWeight(33.2d);
        bpLog.setHeight(173.1d);
        bpLog.setTemperature(30.1d);
        return bpLog;
    }
}

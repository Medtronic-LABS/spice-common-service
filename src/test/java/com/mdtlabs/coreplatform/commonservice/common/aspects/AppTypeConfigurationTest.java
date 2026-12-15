package com.mdtlabs.coreplatform.commonservice.common.aspects;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.AppTypesContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.SelectedAppTypeContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.ClinicalWorkflow;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserChiefdom;
import com.mdtlabs.coreplatform.commonservice.common.repository.HealthFacilityRepository;
import com.mdtlabs.coreplatform.commonservice.common.repository.UserChiefdomRepository;
import org.aspectj.lang.JoinPoint;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * <p>
 * Tests for {@link AppTypeConfiguration#validateAspect(JoinPoint)}, including the chiefdom-scoped
 * user fallback in {@link AppTypeConfiguration#resolveFacilitiesForChiefdomScopedUser()}.
 * </p>
 */
class AppTypeConfigurationTest {

    private final HealthFacilityRepository healthFacilityRepository = mock(HealthFacilityRepository.class);
    private final UserChiefdomRepository userChiefdomRepository = mock(UserChiefdomRepository.class);
    private final AppTypeConfiguration appTypeConfiguration =
            new AppTypeConfiguration(healthFacilityRepository, userChiefdomRepository);
    private final JoinPoint joinPoint = mock(JoinPoint.class);

    private static final Long TENANT_ID = 10L;
    private static final String APP_TYPE_COMMUNITY = "COMMUNITY";
    private static final String APP_TYPE_FACILITY = "FACILITY";

    @AfterEach
    void tearDown() {
        UserSelectedTenantContextHolder.clear();
        SelectedAppTypeContextHolder.clear();
        AppTypesContextHolder.clear();
        UserContextHolder.clear();
    }

    private HealthFacility facilityWithAppTypes(String... appTypes) {
        ClinicalWorkflow clinicalWorkflow = new ClinicalWorkflow();
        clinicalWorkflow.setAppTypes(List.of(appTypes));
        HealthFacility facility = new HealthFacility();
        facility.setClinicalWorkflows(List.of(clinicalWorkflow));
        return facility;
    }

    private UserChiefdom userChiefdom(Long chiefdomId) {
        UserChiefdom userChiefdom = new UserChiefdom();
        userChiefdom.setChiefdomId(chiefdomId);
        return userChiefdom;
    }

    @Test
    void validateAspect_singleAppType_setsSelectedAppType() {
        UserSelectedTenantContextHolder.set(TENANT_ID);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(TENANT_ID))
                .thenReturn(facilityWithAppTypes(APP_TYPE_COMMUNITY));

        appTypeConfiguration.validateAspect(joinPoint);

        assertEquals(APP_TYPE_COMMUNITY, SelectedAppTypeContextHolder.get());
        assertEquals(List.of(APP_TYPE_COMMUNITY), AppTypesContextHolder.get());
    }

    @Test
    void validateAspect_multipleAppTypes_setsNonCommunity() {
        UserSelectedTenantContextHolder.set(TENANT_ID);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(TENANT_ID))
                .thenReturn(facilityWithAppTypes(APP_TYPE_COMMUNITY, APP_TYPE_FACILITY));

        appTypeConfiguration.validateAspect(joinPoint);

        assertEquals(Constants.APP_TYPE_NON_COMMUNITY, SelectedAppTypeContextHolder.get());
        assertEquals(2, AppTypesContextHolder.get().size());
    }

    @Test
    void validateAspect_noDirectFacilityAndNoUserContext_resolvesEmptyAppTypes() {
        UserSelectedTenantContextHolder.set(TENANT_ID);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(TENANT_ID)).thenReturn(null);

        appTypeConfiguration.validateAspect(joinPoint);

        assertTrue(AppTypesContextHolder.get().isEmpty());
    }

    @Test
    void validateAspect_nonChiefdomScopedRole_resolvesEmptyAppTypes() {
        UserSelectedTenantContextHolder.set(TENANT_ID);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(TENANT_ID)).thenReturn(null);
        UserContextDTO userDto = new UserContextDTO();
        userDto.setId(1L);
        userDto.setRoles(List.of(new Role(1L, Constants.ROLE_PROGRAM_ORGANIZER)));
        UserContextHolder.setUserDto(userDto);

        appTypeConfiguration.validateAspect(joinPoint);

        assertTrue(AppTypesContextHolder.get().isEmpty());
    }

    @Test
    void validateAspect_chiefdomScopedRoleWithNoChiefdomIds_resolvesEmptyAppTypes() {
        UserSelectedTenantContextHolder.set(TENANT_ID);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(TENANT_ID)).thenReturn(null);
        UserContextDTO userDto = new UserContextDTO();
        userDto.setId(2L);
        Role heRole = new Role(2L, Constants.ROLE_HE);
        heRole.setChiefdomScoped(true);
        userDto.setRoles(List.of(heRole));
        UserContextHolder.setUserDto(userDto);
        when(userChiefdomRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(2L))
                .thenReturn(List.of());

        appTypeConfiguration.validateAspect(joinPoint);

        assertTrue(AppTypesContextHolder.get().isEmpty());
    }

    @Test
    void validateAspect_chiefdomScopedRole_resolvesFacilitiesViaChiefdom() {
        UserSelectedTenantContextHolder.set(TENANT_ID);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(TENANT_ID)).thenReturn(null);
        UserContextDTO userDto = new UserContextDTO();
        userDto.setId(3L);
        Role heRole = new Role(3L, Constants.ROLE_HE);
        heRole.setChiefdomScoped(true);
        userDto.setRoles(List.of(heRole));
        UserContextHolder.setUserDto(userDto);
        List<Long> chiefdomIds = List.of(100L, 200L);
        when(userChiefdomRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(3L))
                .thenReturn(List.of(userChiefdom(100L), userChiefdom(200L)));
        when(healthFacilityRepository.findByChiefdomIdInAndTypeAndIsDeletedFalseAndIsActiveTrue(
                chiefdomIds, Constants.UPAZILA_HEALTH_COMPLEX))
                .thenReturn(List.of(facilityWithAppTypes(APP_TYPE_COMMUNITY)));

        appTypeConfiguration.validateAspect(joinPoint);

        assertEquals(APP_TYPE_COMMUNITY, SelectedAppTypeContextHolder.get());
    }

    @Test
    void validateAspect_technicalTelecounselorRole_resolvesCommunityAppType() {
        UserSelectedTenantContextHolder.set(TENANT_ID);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(TENANT_ID)).thenReturn(null);
        UserContextDTO userDto = new UserContextDTO();
        userDto.setId(4L);
        Role telecounselorRole = new Role(4L, Constants.ROLE_TECHNICAL_TELECOUNSELOR);
        telecounselorRole.setTelecounselor(true);
        userDto.setRoles(List.of(telecounselorRole));
        UserContextHolder.setUserDto(userDto);

        appTypeConfiguration.validateAspect(joinPoint);

        assertEquals(Constants.APP_TYPE_COMMUNITY, SelectedAppTypeContextHolder.get());
        assertEquals(List.of(Constants.APP_TYPE_COMMUNITY), AppTypesContextHolder.get());
    }

    @Test
    void validateAspect_nonTechnicalTelecounselorRole_resolvesCommunityAppType() {
        UserSelectedTenantContextHolder.set(TENANT_ID);
        when(healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(TENANT_ID)).thenReturn(null);
        UserContextDTO userDto = new UserContextDTO();
        userDto.setId(5L);
        Role telecounselorRole = new Role(5L, Constants.ROLE_NON_TECHNICAL_TELECOUNSELOR);
        telecounselorRole.setTelecounselor(true);
        userDto.setRoles(List.of(telecounselorRole));
        UserContextHolder.setUserDto(userDto);

        appTypeConfiguration.validateAspect(joinPoint);

        assertEquals(Constants.APP_TYPE_COMMUNITY, SelectedAppTypeContextHolder.get());
        assertEquals(List.of(Constants.APP_TYPE_COMMUNITY), AppTypesContextHolder.get());
    }
}

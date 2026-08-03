package com.mdtlabs.coreplatform.commonservice.common.aspects;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.annotations.TenantValidation;
import com.mdtlabs.coreplatform.commonservice.common.contexts.AppTypesContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.SelectedAppTypeContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserChiefdom;
import com.mdtlabs.coreplatform.commonservice.common.repository.HealthFacilityRepository;
import com.mdtlabs.coreplatform.commonservice.common.repository.UserChiefdomRepository;


/**
 * <p>
 * This class is the business logic implementation for validation annotation
 * used under @ConfigureAppType annotation.
 * </p>
 *
 * @author Vishwaeaswaran created on Oct 01, 2024
 */
@Aspect
@Component
public class AppTypeConfiguration {

    private final HealthFacilityRepository healthFacilityRepository;

    private final UserChiefdomRepository userChiefdomRepository;

    public AppTypeConfiguration(HealthFacilityRepository healthFacilityRepository,
                                 UserChiefdomRepository userChiefdomRepository) {
        this.healthFacilityRepository = healthFacilityRepository;
        this.userChiefdomRepository = userChiefdomRepository;
    }

    /**
     * <p>
     * This is a Java aspect that sets the app type in context holder.
     * </p>
     *
     * @param joinPoint {@link JoinPoint} object represents the execution of a method in Spring AOP is given.
     */
    @Before("@annotation(com.mdtlabs.coreplatform.commonservice.common.annotations.ConfigureAppType)")
    public void validateAspect(JoinPoint joinPoint) {
        Long selectedTenantId = UserSelectedTenantContextHolder.get();
        HealthFacility healthFacility =
                healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(selectedTenantId);
        List<HealthFacility> resolvedFacilities = Objects.nonNull(healthFacility)
                ? List.of(healthFacility)
                : resolveFacilitiesForChiefdomScopedUser();
        Set<String> appTypes = new HashSet<>();
        resolvedFacilities.forEach(facility -> facility.getClinicalWorkflows()
                .forEach(clinicalWorkflow -> appTypes.addAll(clinicalWorkflow.getAppTypes())));
        if (appTypes.isEmpty() && isTelecounselor(UserContextHolder.getUserDto())) {
            appTypes.add(Constants.APP_TYPE_COMMUNITY);
        }
        if (Constants.ONE == appTypes.size()) {
            SelectedAppTypeContextHolder.set(appTypes.iterator().next());
        } else if (Constants.ONE < appTypes.size()) {
            SelectedAppTypeContextHolder.set(Constants.APP_TYPE_NON_COMMUNITY);
        }
        AppTypesContextHolder.set(new ArrayList<>(appTypes));
    }

    /**
     * Roles in {@link Constants#CHIEFDOM_SCOPED_ROLES} (e.g. HE) are allocated to a chiefdom
     * (upazila) rather than linked to a tenant health facility directly. For those users, fall
     * back to the Upazila Health Complex(es) linked to their allocated chiefdom(s) so app-type
     * resolution doesn't silently go empty.
     */
    private List<HealthFacility> resolveFacilitiesForChiefdomScopedUser() {
        UserContextDTO userDto = UserContextHolder.getUserDto();
        if (Objects.isNull(userDto) || userDto.getRoles().stream()
                .map(RoleDTO::getName)
                .filter(Objects::nonNull)
                .noneMatch(Constants.CHIEFDOM_SCOPED_ROLES::contains)) {
            return List.of();
        }
        List<Long> chiefdomIds = userChiefdomRepository
                .findByUserIdAndIsDeletedFalseAndIsActiveTrue(userDto.getId())
                .stream()
                .map(UserChiefdom::getChiefdomId)
                .toList();
        if (chiefdomIds.isEmpty()) {
            return List.of();
        }
        return healthFacilityRepository.findByChiefdomIdInAndTypeAndIsDeletedFalseAndIsActiveTrue(
                chiefdomIds, Constants.UPAZILA_HEALTH_COMPLEX);
    }

    /**
     * Telecounselor roles (see {@link Constants#TELECOUNSELOR_ROLES}) have no health facility or
     * chiefdom to derive clinical-workflow app types from — they're treated as COMMUNITY so
     * app-type resolution doesn't silently go empty.
     */
    private boolean isTelecounselor(UserContextDTO userDto) {
        return Objects.nonNull(userDto) && userDto.getRoles().stream()
                .map(RoleDTO::getName)
                .filter(Objects::nonNull)
                .anyMatch(Constants.TELECOUNSELOR_ROLES::contains);
    }
}
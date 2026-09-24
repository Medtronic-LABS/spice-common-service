package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;

/**
 * <p>
 * Regression test for a ModelMapper pitfall found in code review: {@code User.isActive} is a
 * primitive {@code boolean}, and ModelMapper writes a null {@code Boolean} source through as
 * {@code false} rather than leaving the destination at its own default. A request that omits
 * {@code isActive} must still map to an active user - this is exactly what silently deactivated
 * users created via {@code UserServiceImpl.createSuperAdmin} and
 * {@code OrganizationServiceImpl.updateSuperAdmin}, both of which map straight through
 * ModelMapper without the null-safe check {@code OrganizationServiceImpl.mapUser} otherwise
 * applies.
 * </p>
 */
class UserRequestDTOTest {

    @Test
    void isActiveDefaultsToTrueSoOmittingItDoesNotMapToAnInactiveUser() {
        UserRequestDTO request = new UserRequestDTO();

        User mapped = new ModelMapper().map(request, User.class);

        assertTrue(mapped.isActive());
    }
}

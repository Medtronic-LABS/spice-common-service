package com.mdtlabs.coreplatform.commonservice.common.audit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserToken;

/**
 * Unit tests for {@link AuditColumnDenylist} (UHIS-1526).
 */
class AuditColumnDenylistTest {

    @ParameterizedTest
    @ValueSource(strings = {"createdAt", "updatedAt", "createdBy", "updatedBy", "lastLoggedIn",
            "password", "passwordHash", "authToken", "forgetPasswordToken", "forgetPasswordShortToken"})
    void deniesNoiseAndCredentialFields(String property) {
        assertTrue(AuditColumnDenylist.isDenied(property));
    }

    @Test
    void allowsOrdinaryAndNullProperties() {
        assertFalse(AuditColumnDenylist.isDenied("name"));
        assertFalse(AuditColumnDenylist.isDenied(null));
    }

    @Test
    void userTokenIsRestrictedFromAudit() {
        assertTrue(UserToken.class.isAnnotationPresent(RestrictAudit.class));
    }
}

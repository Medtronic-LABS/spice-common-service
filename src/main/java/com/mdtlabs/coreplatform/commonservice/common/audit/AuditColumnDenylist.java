package com.mdtlabs.coreplatform.commonservice.common.audit;

import java.util.Set;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * <p>
 * Property names that are excluded from the {@code audit_log} field-level diff
 * (UHIS-1526). These are high-churn, low-signal bookkeeping columns (framework
 * timestamps and updater ids) plus credential fields that would otherwise produce audit noise on every
 * save/login.
 * </p>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AuditColumnDenylist {

    private static final Set<String> DENIED = Set.of(
            "createdAt",
            "updatedAt",
            "createdBy",
            "updatedBy",
            "lastLoggedIn",
            // Credentials and tokens must never be copied into the audit trail.
            "password",
            "passwordHash",
            "authToken",
            "forgetPasswordToken",
            "forgetPasswordShortToken"
    );

    /**
     * @param propertyName the Hibernate entity property name
     * @return {@code true} if the property must not be recorded in the diff
     */
    public static boolean isDenied(String propertyName) {
        return propertyName != null && DENIED.contains(propertyName);
    }
}

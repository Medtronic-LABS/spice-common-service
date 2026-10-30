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
            // Set when a password reset starts and cleared when it finishes: a mechanism of the
            // reset flow, not a business change. The login-counter and account-block fields are
            // security-relevant and stay audited (UHIS-1526 follow-up, finding 4).
            "forgetPasswordTime",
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

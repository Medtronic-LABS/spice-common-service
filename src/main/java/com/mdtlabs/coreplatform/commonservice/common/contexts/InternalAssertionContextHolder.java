package com.mdtlabs.coreplatform.commonservice.common.contexts;

/**
 * <p>
 * Carries the raw {@code X-Internal-Assertion} value for the current request thread, mirroring
 * {@code AsyncSpiceUserContextHolder}'s own {@code ThreadLocal} shape. Populated by
 * {@code AuthenticationFilter} on every authenticated request - either with the assertion received
 * on the inbound request (fast path) or with the one freshly minted by auth-service during the
 * legacy full-validate call - so it is available for this service's own outbound Feign calls to
 * forward. Each service's {@code FeignConfig} (and common-service's {@code RestTemplateConfig})
 * reads this holder and attaches it as the {@code X-Internal-Assertion} header on outbound calls.
 * </p>
 */
public final class InternalAssertionContextHolder {

    private static final ThreadLocal<String> INTERNAL_ASSERTION = new ThreadLocal<>();

    private InternalAssertionContextHolder() {
    }

    public static void set(String assertion) {
        INTERNAL_ASSERTION.set(assertion);
    }

    public static String get() {
        return INTERNAL_ASSERTION.get();
    }

    public static void clear() {
        INTERNAL_ASSERTION.remove();
    }
}

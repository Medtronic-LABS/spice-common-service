package com.mdtlabs.coreplatform.commonservice.common.logger;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * <p>
 * Runs first on every request and puts a {@code traceId} into the MDC, so each log line of that
 * request carries it (UHIS-3151). The id comes from {@code X-Request-Id}, then from the trace-id
 * part of a W3C {@code traceparent}, and otherwise is generated. Both headers are untrusted, so a
 * value is used only when it matches {@code [A-Za-z0-9-]{1,64}}. The id is echoed back on the
 * response, and outbound Feign/RestTemplate calls forward it (see {@link MdcPropagationConfig}).
 * {@code AuthenticationFilter} adds {@code userId}/{@code tenantId} once the user is known. The
 * whole MDC is cleared when the request finishes, so pooled threads don't leak values.
 * </p>
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MdcFilter extends OncePerRequestFilter {

    public static final String HEADER_REQUEST_ID = "X-Request-Id";
    public static final String HEADER_TRACEPARENT = "traceparent";
    public static final String TRACE_ID = "traceId";
    public static final String USER_ID = "userId";
    public static final String TENANT_ID = "tenantId";
    /**
     * Message-queue header names that carry the log context to consumers. They are for log
     * correlation only and must never be used to authenticate or authorise anything.
     */
    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_TENANT_ID = "X-Tenant-Id";

    private static final Pattern VALID_ID = Pattern.compile("[A-Za-z0-9-]{1,64}");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String traceId = resolveTraceId(request);
        MDC.put(TRACE_ID, traceId);
        response.setHeader(HEADER_REQUEST_ID, traceId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }

    static String resolveTraceId(HttpServletRequest request) {
        String requestId = request.getHeader(HEADER_REQUEST_ID);
        if (isValid(requestId)) {
            return requestId;
        }
        // traceparent = version-traceid-parentid-flags, e.g. 00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01
        String traceparent = request.getHeader(HEADER_TRACEPARENT);
        if (traceparent != null) {
            String[] parts = traceparent.split("-");
            if (parts.length == 4 && isValid(parts[1])) {
                return parts[1];
            }
        }
        return UUID.randomUUID().toString();
    }

    /**
     * True when {@code id} is safe to put in the MDC and logs: {@code [A-Za-z0-9-]{1,64}}. Use it for
     * any id read from an untrusted source (HTTP header, message header).
     */
    public static boolean isValid(String id) {
        return id != null && VALID_ID.matcher(id).matches();
    }
}

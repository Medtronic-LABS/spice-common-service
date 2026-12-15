package com.mdtlabs.coreplatform.commonservice.common.logger;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import jakarta.servlet.ServletException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import feign.RequestTemplate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MdcFilterTest {

    private final MdcFilter filter = new MdcFilter();

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    /** Runs the filter and returns the traceId the downstream chain saw in the MDC. */
    private String traceIdSeenByChain(MockHttpServletRequest request, MockHttpServletResponse response) throws Exception {
        AtomicReference<String> seen = new AtomicReference<>();
        filter.doFilter(request, response, (req, res) -> seen.set(MDC.get(MdcFilter.TRACE_ID)));
        return seen.get();
    }

    @Test
    void usesValidRequestIdAndEchoesIt() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(MdcFilter.HEADER_REQUEST_ID, "abc-123");
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertEquals("abc-123", traceIdSeenByChain(request, response));
        assertEquals("abc-123", response.getHeader(MdcFilter.HEADER_REQUEST_ID));
        assertNull(MDC.get(MdcFilter.TRACE_ID));
    }

    @Test
    void fallsBackToTraceparentTraceId() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(MdcFilter.HEADER_TRACEPARENT, "00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01");

        assertEquals("4bf92f3577b34da6a3ce929d0e0e4736", traceIdSeenByChain(request, new MockHttpServletResponse()));
    }

    @Test
    void rejectsInvalidHeadersAndGeneratesUuid() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(MdcFilter.HEADER_REQUEST_ID, "bad id\n{\"forged\":1}");
        request.addHeader(MdcFilter.HEADER_TRACEPARENT, "garbage");

        String traceId = traceIdSeenByChain(request, new MockHttpServletResponse());

        assertDoesNotThrow(() -> UUID.fromString(traceId));
    }

    @Test
    void rejectsOverlongRequestId() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(MdcFilter.HEADER_REQUEST_ID, "a".repeat(65));

        assertNotEquals("a".repeat(65), traceIdSeenByChain(request, new MockHttpServletResponse()));
    }

    @Test
    void isValidAcceptsSafeIdsAndRejectsUnsafeOnes() {
        assertTrue(MdcFilter.isValid("abc-123"));
        assertTrue(MdcFilter.isValid("42"));
        assertTrue(MdcFilter.isValid("a".repeat(64)));
        org.junit.jupiter.api.Assertions.assertFalse(MdcFilter.isValid(null));
        org.junit.jupiter.api.Assertions.assertFalse(MdcFilter.isValid(""));
        org.junit.jupiter.api.Assertions.assertFalse(MdcFilter.isValid("a".repeat(65)));
        org.junit.jupiter.api.Assertions.assertFalse(MdcFilter.isValid("bad id\n{\"forged\":1}"));
    }

    @Test
    void clearsWholeMdcEvenWhenChainThrows() {
        MockHttpServletRequest request = new MockHttpServletRequest();

        assertThrows(ServletException.class, () -> filter.doFilter(request, new MockHttpServletResponse(), (req, res) -> {
            MDC.put(MdcFilter.USER_ID, "42");
            throw new ServletException("boom");
        }));
        assertNull(MDC.get(MdcFilter.USER_ID));
        assertNull(MDC.get(MdcFilter.TRACE_ID));
    }

    @Test
    void feignInterceptorForwardsTraceIdOnlyWhenPresent() {
        MdcPropagationConfig config = new MdcPropagationConfig();
        RequestTemplate without = new RequestTemplate();
        config.mdcTraceIdFeignInterceptor().apply(without);
        assertTrue(without.headers().getOrDefault(MdcFilter.HEADER_REQUEST_ID, java.util.List.of()).isEmpty());

        MDC.put(MdcFilter.TRACE_ID, "t-1");
        RequestTemplate with = new RequestTemplate();
        config.mdcTraceIdFeignInterceptor().apply(with);
        assertEquals("t-1", with.headers().get(MdcFilter.HEADER_REQUEST_ID).iterator().next());
    }

    @Test
    void taskDecoratorCopiesCallerMdcAndRestoresWorkerMdc() {
        MDC.put(MdcFilter.TRACE_ID, "caller");
        Runnable decorated = new MdcPropagationConfig().mdcTaskDecorator().decorate(() ->
                assertEquals("caller", MDC.get(MdcFilter.TRACE_ID)));

        Map<String, String> workerContext = new HashMap<>();
        workerContext.put(MdcFilter.TRACE_ID, "worker");
        MDC.setContextMap(workerContext);
        decorated.run();

        assertEquals("worker", MDC.get(MdcFilter.TRACE_ID));
    }
}

package com.mdtlabs.coreplatform.commonservice.common.logger;

import java.util.Map;

import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;

import feign.RequestInterceptor;

/**
 * <p>
 * Carries the request's MDC trace context beyond the request thread (UHIS-3151). The RestTemplate
 * side lives in {@code RestTemplateConfig.internalAssertionHeaderInterceptor}.
 * </p>
 */
@Configuration
public class MdcPropagationConfig {

    /**
     * Global Feign interceptor: every Feign client picks up RequestInterceptor beans from the
     * application context, next to each service's own FeignConfig interceptors.
     */
    @Bean
    public RequestInterceptor mdcTraceIdFeignInterceptor() {
        return template -> {
            String traceId = MDC.get(MdcFilter.TRACE_ID);
            if (traceId != null) {
                template.header(MdcFilter.HEADER_REQUEST_ID, traceId);
            }
        };
    }

    /**
     * Copies the caller's MDC onto Spring-managed executor threads (Boot applies a single
     * TaskDecorator bean to its auto-configured executor, i.e. @Async and MVC async).
     * ponytail: raw Executors/CompletableFuture.*Async(..) without an executor bypass this; wrap
     * those with this decorator if their logs need the traceId.
     */
    @Bean
    public TaskDecorator mdcTaskDecorator() {
        return runnable -> {
            Map<String, String> context = MDC.getCopyOfContextMap();
            return () -> {
                Map<String, String> previous = MDC.getCopyOfContextMap();
                if (context == null) {
                    MDC.clear();
                } else {
                    MDC.setContextMap(context);
                }
                try {
                    runnable.run();
                } finally {
                    if (previous == null) {
                        MDC.clear();
                    } else {
                        MDC.setContextMap(previous);
                    }
                }
            };
        };
    }
}

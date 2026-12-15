package com.mdtlabs.coreplatform.commonservice;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.InternalAssertionContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.logger.MdcFilter;

/**
 * Configuration class for customizing {@link RestTemplate} instances.
 * <p>
 * Builds a shared {@link RestTemplate} with an explicit Apache HttpClient 5
 * {@link PoolingHttpClientConnectionManager}. Without this, Spring Boot 3 cannot
 * auto-detect a pooled factory (httpclient5 is not otherwise on the classpath) and
 * whichever client wins defaults to a small pool — a latent throttle behind application
 * concurrency limiters such as fhir-mapper's {@code FHIR_CLIENT_MAX_CONCURRENT_REQUESTS}.
 * </p>
 * <p>
 * Pool size defaults to 80 to match that limiter; override via {@code app.http.pool.*}
 * (fhir-mapper wires these to the same env vars as the semaphore).
 * </p>
 *
 * @author Nandhakumar
 * @since 05 Feb 2024
 */
@Configuration
public class RestTemplateConfig {

    @Value("${app.connectionTimeOut:30000}")
    private Long connectionTimeOut;

    @Value("${app.readTimeOut:30000}")
    private Long readTimeOut;

    /** Total connections across all routes; size to match expected concurrent outbound calls. */
    @Value("${app.http.pool.max-total:80}")
    private int poolMaxTotal;

    /** Max connections to a single host (e.g. fhirserver); same as max-total when traffic is one route. */
    @Value("${app.http.pool.max-per-route:80}")
    private int poolMaxPerRoute;

    /** Idle connections older than this are evicted by the HttpClient reaper thread. */
    @Value("${app.http.pool.idle-evict-seconds:30}")
    private int poolIdleEvictSeconds;

    /**
     * Pooled Apache HttpClient 5 request factory. Registered as a bean so Spring invokes
     * {@link HttpComponentsClientHttpRequestFactory#destroy()} and closes the connection manager.
     */
    @Bean
    public ClientHttpRequestFactory clientHttpRequestFactory() {
        PoolingHttpClientConnectionManager connectionManager = PoolingHttpClientConnectionManagerBuilder.create()
                .setMaxConnTotal(poolMaxTotal)
                .setMaxConnPerRoute(poolMaxPerRoute)
                .setDefaultConnectionConfig(ConnectionConfig.custom()
                        .setConnectTimeout(Timeout.ofMilliseconds(connectionTimeOut))
                        .setSocketTimeout(Timeout.ofMilliseconds(readTimeOut))
                        .build())
                .build();

        CloseableHttpClient httpClient = HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setConnectionRequestTimeout(Timeout.ofMilliseconds(connectionTimeOut))
                        .setResponseTimeout(Timeout.ofMilliseconds(readTimeOut))
                        .build())
                .evictExpiredConnections()
                .evictIdleConnections(TimeValue.ofSeconds(poolIdleEvictSeconds))
                .build();

        return new HttpComponentsClientHttpRequestFactory(httpClient);
    }

    /**
     * Attaches {@link Constants#HEADER_INTERNAL_ASSERTION} - when {@link InternalAssertionContextHolder}
     * has been set for the current thread - onto every outbound call made through the shared
     * {@link RestTemplate}, so a downstream service (e.g. fhirserver, reached from fhir-mapper's
     * {@code RestApiUtil}) can authenticate the request via {@code AuthenticationFilter}'s
     * internal-assertion fast path instead of round-tripping to auth-service for a full token
     * validation on every call. Mirrors the Feign-side {@code internalAssertionHeaderInterceptor}
     * beans; absent on every call path that never set the holder, a strict no-op then.
     */
    @Bean
    public ClientHttpRequestInterceptor internalAssertionHeaderInterceptor() {
        return (request, body, execution) -> {
            String internalAssertion = InternalAssertionContextHolder.get();
            if (StringUtils.isNotBlank(internalAssertion)) {
                request.getHeaders().add(Constants.HEADER_INTERNAL_ASSERTION, internalAssertion);
            }
            String traceId = MDC.get(MdcFilter.TRACE_ID);
            if (traceId != null) {
                request.getHeaders().set(MdcFilter.HEADER_REQUEST_ID, traceId);
            }
            return execution.execute(request, body);
        };
    }

    /**
     * Creates and configures a {@link RestTemplate} bean backed by the pooled request factory.
     *
     * @param clientHttpRequestFactory     Pooled HttpClient 5 request factory.
     * @param restTemplateResponseErrorHandler Custom error handler for REST client errors.
     * @param internalAssertionHeaderInterceptor Forwards the internal-assertion header (see above).
     * @return Configured {@link RestTemplate} instance.
     */
    @Bean
    public RestTemplate getRestTemplate(ClientHttpRequestFactory clientHttpRequestFactory,
                                        RestTemplateResponseErrorHandler restTemplateResponseErrorHandler,
                                        ClientHttpRequestInterceptor internalAssertionHeaderInterceptor) {
        RestTemplate restTemplate = new RestTemplate(clientHttpRequestFactory);
        restTemplate.setErrorHandler(restTemplateResponseErrorHandler);
        restTemplate.setInterceptors(List.of(internalAssertionHeaderInterceptor));
        return restTemplate;
    }
}

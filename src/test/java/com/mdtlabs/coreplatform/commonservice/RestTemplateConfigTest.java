package com.mdtlabs.coreplatform.commonservice;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.slf4j.MDC;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.InterceptingClientHttpRequestFactory;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import com.mdtlabs.coreplatform.commonservice.common.logger.MdcFilter;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RestTemplateConfigTest {

    @InjectMocks
    private RestTemplateConfig restTemplateConfig;

    @Mock
    private RestTemplateResponseErrorHandler restTemplateResponseErrorHandler;

    @Mock
    private ClientHttpRequestInterceptor internalAssertionHeaderInterceptor;

    @Test
    void clientHttpRequestFactory() throws Exception {
        setPoolFields();

        ClientHttpRequestFactory factory = restTemplateConfig.clientHttpRequestFactory();

        Assertions.assertNotNull(factory);
        Assertions.assertInstanceOf(HttpComponentsClientHttpRequestFactory.class, factory);
        destroy(factory);
    }

    @Test
    void getRestTemplate() throws Exception {
        setPoolFields();
        ClientHttpRequestFactory factory = restTemplateConfig.clientHttpRequestFactory();

        RestTemplate restTemplate = restTemplateConfig.getRestTemplate(factory, restTemplateResponseErrorHandler,
                internalAssertionHeaderInterceptor);

        Assertions.assertNotNull(restTemplate);
        Assertions.assertInstanceOf(InterceptingClientHttpRequestFactory.class, restTemplate.getRequestFactory());
        Assertions.assertTrue(restTemplate.getInterceptors().contains(internalAssertionHeaderInterceptor));
        Assertions.assertSame(restTemplateResponseErrorHandler, restTemplate.getErrorHandler());
        destroy(factory);
    }

    @Test
    void internalAssertionHeaderInterceptorForwardsTraceIdFromMdc() throws Exception {
        MDC.put(MdcFilter.TRACE_ID, "trace-123");
        try {
            MockClientHttpRequest request = interceptOutboundCall();

            Assertions.assertEquals("trace-123", request.getHeaders().getFirst(MdcFilter.HEADER_REQUEST_ID));
        } finally {
            MDC.clear();
        }
    }

    @Test
    void internalAssertionHeaderInterceptorOmitsTraceIdWhenMdcEmpty() throws Exception {
        MDC.clear();

        MockClientHttpRequest request = interceptOutboundCall();

        Assertions.assertFalse(request.getHeaders().containsKey(MdcFilter.HEADER_REQUEST_ID));
    }

    private MockClientHttpRequest interceptOutboundCall() throws Exception {
        MockClientHttpRequest request = new MockClientHttpRequest();
        restTemplateConfig.internalAssertionHeaderInterceptor()
                .intercept(request, new byte[0], (req, body) -> new MockClientHttpResponse(new byte[0], HttpStatus.OK));
        return request;
    }

    private void setPoolFields() {
        ReflectionTestUtils.setField(restTemplateConfig, "connectionTimeOut", 30000L);
        ReflectionTestUtils.setField(restTemplateConfig, "readTimeOut", 30000L);
        ReflectionTestUtils.setField(restTemplateConfig, "poolMaxTotal", 80);
        ReflectionTestUtils.setField(restTemplateConfig, "poolMaxPerRoute", 80);
        ReflectionTestUtils.setField(restTemplateConfig, "poolIdleEvictSeconds", 30);
    }

    private void destroy(ClientHttpRequestFactory factory) throws Exception {
        if (factory instanceof DisposableBean disposableBean) {
            disposableBean.destroy();
        }
    }
}

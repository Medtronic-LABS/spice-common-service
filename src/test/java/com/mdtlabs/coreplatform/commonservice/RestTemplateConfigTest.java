package com.mdtlabs.coreplatform.commonservice;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.InterceptingClientHttpRequestFactory;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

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

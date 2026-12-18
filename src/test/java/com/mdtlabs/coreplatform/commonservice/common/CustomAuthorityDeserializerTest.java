package com.mdtlabs.coreplatform.commonservice.common;

import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import tools.jackson.core.JsonParser;
import org.mockito.quality.Strictness;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CustomAuthorityDeserializerTest {

    @InjectMocks
    CustomAuthorityDeserializer customAuthorityDeserializer;

    @Test
    void deserialize() {
        //given
        DeserializationContext deserializationContext = Mockito.mock(DeserializationContext.class);
        ObjectMapper mapper = new ObjectMapper();
        JsonParser jsonParser = mapper.createParser(TestConstants.JSON);
        Mockito.when(deserializationContext.readTree(jsonParser)).thenReturn(mapper.readTree(TestConstants.JSON));
        //then
        Object result = customAuthorityDeserializer.deserialize(jsonParser, deserializationContext);
        List<GrantedAuthority> grantedAuthorities = (List<GrantedAuthority>)result;
        Assertions.assertNotNull(grantedAuthorities);
        Assertions.assertEquals(Constants.ONE, grantedAuthorities.size());
        jsonParser.close();
    }
}
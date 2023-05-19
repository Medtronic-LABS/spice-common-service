package com.mdtlabs.coreplatform.common;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import com.fasterxml.jackson.core.JsonParser;
import org.mockito.quality.Strictness;
import org.springframework.security.core.GrantedAuthority;

import java.io.IOException;
import java.util.List;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CustomAuthorityDeserializerTest {

    @InjectMocks
    CustomAuthorityDeserializer customAuthorityDeserializer;

    @Test
    void deserialize() throws IOException {
        //given
        DeserializationContext deserializationContext = Mockito.mock(DeserializationContext.class);
        String json = "{\"property\": {\"authority\": \"value\"}}";
        ObjectMapper mapper = new ObjectMapper();
        JsonParser jsonParser = mapper.getFactory().createParser(json);
        //then
        Object result = customAuthorityDeserializer.deserialize(jsonParser, deserializationContext);
        List<GrantedAuthority> grantedAuthorities = (List<GrantedAuthority>)result;
        Assertions.assertNotNull(grantedAuthorities);
        Assertions.assertEquals(1, grantedAuthorities.size());
        jsonParser.close();
    }
}

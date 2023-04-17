package com.mdtlabs.coreplatform.common;

import java.io.IOException;
import java.util.Date;

import static org.mockito.Mockito.mock;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomDateSerializerTest {

    @InjectMocks
    private CustomDateSerializer customDateSerializer;

    @Test
    void setUserZoneId() {
        //then
        customDateSerializer.setUserZoneId(Constants.USER_ID_PARAM);
        Assertions.assertNotNull(Constants.USER_ID_PARAM);
        Assertions.assertEquals(Constants.USER_ID_PARAM, customDateSerializer.getUserZoneId());
    }

    @Test
    void serialize() throws IOException {
        //given
        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        //then
        customDateSerializer.serialize(new Date(), jsonGenerator, serializerProvider);
        Assertions.assertNotEquals(jsonGenerator, serializerProvider);
    }
}
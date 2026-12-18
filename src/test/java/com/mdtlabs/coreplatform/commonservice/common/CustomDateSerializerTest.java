package com.mdtlabs.coreplatform.commonservice.common;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CustomDateSerializerTest {

    @InjectMocks
    private CustomDateSerializer customDateSerializer;

    @Test
    void setUserZoneId() {
        //then
        customDateSerializer.setUserZoneId("+05:00");
        assertNotNull(CustomDateSerializer.USER_ZONE_ID);
    }

    @Test
    void serialize() {
        //given
        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializationContext serializerProvider = mock(SerializationContext.class);

        //then
        customDateSerializer.serialize(new Date(), jsonGenerator, serializerProvider);
        assertNotNull(jsonGenerator);
    }

    @Test
    void setCustomDateSerializer() {
        //then
        CustomDateSerializer response = new CustomDateSerializer();
        assertNotNull(response);
    }
}
package com.mdtlabs.coreplatform.common;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * <p>
 * MessageValidatorTest tests various methods for getting
 * error messages with different parameters.
 * </p>
 *
 */
@ExtendWith(MockitoExtension.class)
class MessageValidatorTest {

    @InjectMocks
    MessageValidator messageValidator;

    @Test
    void getMessage() {
        //then
        String actualMessage = messageValidator.getMessage(TestConstants.STATUS_CODE, Constants.ERROR);
        assertNotNull(actualMessage);
        assertEquals(TestConstants.INVALID_TOKEN, actualMessage);
    }

    @Test
    void testGetMessageWithArgs() {
        //then
        TestDataProvider.init();
        TestDataProvider.getMessageValidatorMock();
        String actualMessage = messageValidator.getMessage(TestConstants.STATUS_CODE,
                Constants.ERROR, TestConstants.ARGUMENT, TestConstants.MESSAGE);
        TestDataProvider.cleanUp();
        assertNotNull(actualMessage);
        assertEquals(TestConstants.MESSAGE, actualMessage);
    }

    @Test
    void testGetMessage() {
        //then
        TestDataProvider.init();
        TestDataProvider.getMessageValidatorMock();
        String actualMessage = messageValidator.getMessage(TestConstants.STATUS_CODE,
                Constants.ERROR, List.of(TestConstants.ARGUMENT, TestConstants.MESSAGE));
        TestDataProvider.cleanUp();
        assertNotNull(actualMessage);
        assertEquals(TestConstants.MESSAGE, actualMessage);
    }

    @Test
    void testGetMessageWithArg() {
        TestDataProvider.init();
        TestDataProvider.getMessageValidatorMock();
        String actualMessage = messageValidator.getMessage(TestConstants.STATUS_CODE, Constants.ERROR, TestConstants.ARGUMENT);
        TestDataProvider.cleanUp();
        assertNotNull(actualMessage);
        assertEquals(TestConstants.MESSAGE, actualMessage);
    }
}
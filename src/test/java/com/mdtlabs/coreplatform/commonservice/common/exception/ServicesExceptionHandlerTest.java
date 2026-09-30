package com.mdtlabs.coreplatform.commonservice.common.exception;

import org.apache.catalina.connector.ClientAbortException;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mockStatic;

/**
 * <p>
 * ServicesExceptionHandlerTest class used to test all possible positive
 * and negative cases for all methods and conditions used in ServicesExceptionHandler class.
 * </p>
 */
class ServicesExceptionHandlerTest {

    private final ServicesExceptionHandler servicesExceptionHandler = new ServicesExceptionHandler();

    @Test
    void handleClientAbortException_logsAtInfo_withoutAttemptingAResponseBody() {
        ClientAbortException clientAbortException = new ClientAbortException(new java.io.IOException("Broken pipe"));

        try (MockedStatic<Logger> mockedLogger = mockStatic(Logger.class)) {
            servicesExceptionHandler.handleClientAbortException(clientAbortException);

            mockedLogger.verify(() -> Logger.logInfo(contains("Broken pipe")));
        }
    }
}

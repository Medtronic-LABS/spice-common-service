package com.mdtlabs.coreplatform.commonservice.common.exception;

import jakarta.validation.ConstraintViolationException;

import org.apache.catalina.connector.ClientAbortException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.transaction.TransactionSystemException;

import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;

/**
 * <p>
 * ServicesExceptionHandlerTest class used to test all possible positive
 * and negative cases for all methods and conditions used in ServicesExceptionHandler class.
 * </p>
 */
class ServicesExceptionHandlerTest {

    private final ServicesExceptionHandler servicesExceptionHandler = new ServicesExceptionHandler();

    @BeforeEach
    void setUp() {
        servicesExceptionHandler.initiateErrorCodeToResolver();
    }

    @Test
    void handleClientAbortException_logsAtInfo_withoutAttemptingAResponseBody() {
        ClientAbortException clientAbortException = new ClientAbortException(new java.io.IOException("Broken pipe"));

        try (MockedStatic<Logger> mockedLogger = mockStatic(Logger.class)) {
            servicesExceptionHandler.handleClientAbortException(clientAbortException);

            mockedLogger.verify(() -> Logger.logInfo(contains("Broken pipe")));
        }
    }

    @Test
    void handleBadRequest_logsAtWarn_withoutAStackTrace() {
        BadRequestException badRequestException = new BadRequestException(20001);

        try (MockedStatic<Logger> mockedLogger = mockStatic(Logger.class)) {
            servicesExceptionHandler.handleBadRequest(badRequestException);

            mockedLogger.verify(() -> Logger.logWarn(anyString()));
            mockedLogger.verify(() -> Logger.logError(anyString(), any(Exception.class)), never());
        }
    }

    @Test
    void exceptionHandler_catchAll_logsAtError_withTheThrowable() {
        Exception exception = new IllegalStateException("unexpected failure");

        try (MockedStatic<Logger> mockedLogger = mockStatic(Logger.class)) {
            servicesExceptionHandler.exceptionHandler(exception);

            mockedLogger.verify(() -> Logger.logError(anyString(), eq(exception)));
            mockedLogger.verify(() -> Logger.logWarn(anyString()), never());
        }
    }

    /**
     * The handler's {@code @ResponseStatus} (412) and response body (500) already disagree, and the
     * ticket's rule is "5xx-class failure -> ERROR with throwable" - a bulk WARN-ification of every
     * handler in the file must not silently drop the trace on this one too.
     */
    @Test
    void runtimeExceptionHandler_invalidPath_logsAtError_withTheThrowable() {
        InvalidPathException invalidPathException = new InvalidPathException(20002, "bad path");

        try (MockedStatic<Logger> mockedLogger = mockStatic(Logger.class)) {
            servicesExceptionHandler.runtimeExceptionHandler(invalidPathException);

            mockedLogger.verify(() -> Logger.logError(anyString(), eq(invalidPathException)));
            mockedLogger.verify(() -> Logger.logWarn(anyString()), never());
        }
    }

    @Test
    void handleTransactionSystemException_beanValidationRootCause_logsAtWarn_withoutAStackTrace() {
        ConstraintViolationException beanValidationFailure = new ConstraintViolationException("invalid field", null);
        TransactionSystemException transactionSystemException =
                new TransactionSystemException("could not commit", beanValidationFailure);

        try (MockedStatic<Logger> mockedLogger = mockStatic(Logger.class)) {
            servicesExceptionHandler.handleTransactionSystemException(transactionSystemException);

            mockedLogger.verify(() -> Logger.logWarn(anyString()));
            mockedLogger.verify(() -> Logger.logError(anyString(), any(Exception.class)), never());
        }
    }

    @Test
    void handleTransactionSystemException_nonValidationRootCause_logsAtError_withTheThrowable() {
        JpaSystemException deadlock = new JpaSystemException(new RuntimeException("deadlock detected"));
        TransactionSystemException transactionSystemException =
                new TransactionSystemException("could not commit", deadlock);

        try (MockedStatic<Logger> mockedLogger = mockStatic(Logger.class)) {
            servicesExceptionHandler.handleTransactionSystemException(transactionSystemException);

            mockedLogger.verify(() -> Logger.logError(anyString(), eq(transactionSystemException)));
            mockedLogger.verify(() -> Logger.logWarn(anyString()), never());
        }
    }
}

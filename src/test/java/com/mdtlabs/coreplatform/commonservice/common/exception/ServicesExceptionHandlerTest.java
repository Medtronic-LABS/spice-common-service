package com.mdtlabs.coreplatform.commonservice.common.exception;

import jakarta.validation.ConstraintViolationException;

import org.apache.catalina.connector.ClientAbortException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.context.request.ServletWebRequest;

import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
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

    /**
     * UHIS-3620: proves the override surfaces the real serialization-failure cause
     * ({@code ex.getMessage()}) instead of letting {@link org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler}'s
     * default {@code handleHttpMessageNotWritable} hardcode the literal "Failed to write request"
     * placeholder in the body, and that the failure is logged through this class's own
     * {@link Logger} (with the real throwable, per UHIS-3148's ERROR+throwable convention for a
     * server-side-fault handler) instead of bypassing it.
     */
    @Test
    void handleHttpMessageNotWritable_logsAndReturnsRealCauseInsteadOfGenericPlaceholder() {
        servicesExceptionHandler.initiateErrorCodeToResolver();
        HttpMessageNotWritableException exception =
                new HttpMessageNotWritableException("Could not write JSON: failed to lazily initialize a collection");
        ServletWebRequest request = new ServletWebRequest(new MockHttpServletRequest());

        try (MockedStatic<Logger> mockedLogger = mockStatic(Logger.class)) {
            ResponseEntity<Object> response = servicesExceptionHandler.handleHttpMessageNotWritable(exception,
                    new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);

            mockedLogger.verify(() -> Logger.logError(contains(HttpMessageNotWritableException.class.getName()),
                    eq(exception)));
            ErrorMessage body = assertInstanceOf(ErrorMessage.class, response.getBody());
            assertEquals("Could not write JSON: failed to lazily initialize a collection", body.getMessage());
            assertFalse(body.getMessage().contains("Failed to write request"));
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

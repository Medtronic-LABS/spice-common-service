package com.mdtlabs.coreplatform.common.exception;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.*;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
//import javax.validation.*;
//import javax.validation.ConstraintViolationException;
import javax.servlet.http.HttpServletResponse;

import org.json.JSONObject;
import org.springframework.http.*;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.*;
import org.springframework.web.bind.*;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.HttpClientErrorException.Unauthorized;
import org.springframework.web.context.request.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.logger.SpiceLogger;
import com.mdtlabs.coreplatform.common.util.StringUtil;

import feign.FeignException;

/**
 * This class is used to handle TeleCounselorException.
 *
 * @author Vigneshkumar Created on 30 Jun 2022
 */
@ControllerAdvice
public class ServicesExceptionHandler extends ResponseEntityExceptionHandler {

    private ExceptionResolver resolver;

    @PostConstruct
    public final void initiateErrorCodeToResolver() {
        resolver = new ExceptionResolverImpl();
    }

    /**
     *
     * @param runtimeException
     * @return
     */
    @ResponseStatus(HttpStatus.PRECONDITION_FAILED)
    @ExceptionHandler(value = InvalidPathException.class)
    @ResponseBody
    public ErrorMessage runtimeExceptionHandler(RuntimeException runtimeException) {
        SpiceLogger.logError(StringUtil.constructString(runtimeException.getClass().getName(),
                ExceptionConstants.MESSAGE_GENERIC, getErrorStackString(runtimeException)));

        return resolver.resolveError(HttpStatus.INTERNAL_SERVER_ERROR, runtimeException.getMessage());
    }

    /**
     *
     * @param ex      the exception
     * @param headers the headers to be written to the response
     * @param status  the selected response status
     * @param request the current request
     * @return
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatus status, WebRequest request) {
        SpiceLogger.logError(StringUtil.constructString(ex.getClass().getName(), ExceptionConstants.MESSAGE_GENERIC,
                getErrorStackString(ex)));
        List rejectedValues = ex.getBindingResult().getAllErrors().stream().map(a -> a.getDefaultMessage())
                .collect(Collectors.toList());
        // to get list of field names that violates constraint
        // String stringArg =
        // String.valueOf(rejectedValues.stream().reduce((string1, string2) -> string1 +
        // ", " + string2));
        return handleExceptionInternal(ex, resolver.resolveError(HttpStatus.BAD_REQUEST, rejectedValues.toString()),
                headers, status, request);
    }

    /**
     *
     * @param exception
     * @return
     */
    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(value = DataConflictException.class)
    @ResponseBody
    protected final ErrorMessage handleDataConflict(DataConflictException exception) {
        SpiceLogger.logError(StringUtil.constructString(exception.getClass().getName(),
                ExceptionConstants.MESSAGE_GENERIC, getErrorStackString(exception)));
        return resolver.resolveError(HttpStatus.CONFLICT, exception.getMessage());
    }

    /**
     *
     * @param servicesException
     * @return
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = SpiceValidation.class)
    @ResponseBody
    protected final ErrorMessage handleSpiceValidation(ServicesException servicesException) {
        SpiceLogger.logError(StringUtil.constructString(servicesException.getClass().getName(),
                ExceptionConstants.MESSAGE_GENERIC, getErrorStackString(servicesException)));
        return resolver.resolveError(HttpStatus.BAD_REQUEST, servicesException.getMessage());
    }

    /**
     *
     * @param exception
     * @return
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = BadRequestException.class)
    @ResponseBody
    protected final ErrorMessage handleBadRequest(BadRequestException exception) {

        SpiceLogger.logError(StringUtil.constructString(exception.getClass().getName(),
                ExceptionConstants.MESSAGE_GENERIC, getErrorStackString(exception)));
        return resolver.resolveError(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    /**
     *
     * @param exception
     * @return
     */
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(value = DataNotFoundException.class)
    @ResponseBody
    protected final ErrorMessage handleDataNotFoundException(DataNotFoundException exception) {
        SpiceLogger.logError(StringUtil.constructString(exception.getClass().getName(),
                ExceptionConstants.MESSAGE_GENERIC, getErrorStackString(exception)));
        return resolver.resolveError(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    // /**
    // *
    // * @param validationException
    // * @return
    // */
    // @ResponseStatus(HttpStatus.BAD_REQUEST)
    // @ExceptionHandler(value = ConstraintViolationException.class)
    // @ResponseBody
    // public ErrorMessage
    // handleConstraintViolationException(ConstraintViolationException
    // validationException) {
    // SpiceLogger.logError(
    // StringUtil.constructString(validationException.getClass().getName(),
    // ExceptionConstants.MESSAGE_GENERIC,
    // getErrorStackString(validationException)));
    // return resolver.resolveError(HttpStatus.BAD_REQUEST,
    // validationException.getConstraintViolations().stream().map(a ->
    // a.getMessage())
    // .collect(Collectors.toList()).toString());
    // }

    /**
     *
     * @param validationException
     * @return
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = TransactionSystemException.class)
    @ResponseBody
    public ErrorMessage handleTransactionSystemException(TransactionSystemException validationException) {
        SpiceLogger.logError(StringUtil.constructString(validationException.getClass().getName(),
                ExceptionConstants.MESSAGE_GENERIC, getErrorStackString(validationException)));
        return resolver.resolveError(HttpStatus.BAD_REQUEST, validationException.getMessage());
    }

    /**
     *
     * @param exception
     * @return
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(value = Exception.class)
    @ResponseBody
    public ErrorMessage exceptionHandler(Exception exception) {
        SpiceLogger.logError(StringUtil.constructString(exception.getClass().getName(),
                ExceptionConstants.MESSAGE_GENERIC, getErrorStackString(exception)));

        return resolver.resolveError(HttpStatus.INTERNAL_SERVER_ERROR, exception.getMessage());
    }

    /**
     *
     * @param error
     * @return
     */
    private String getErrorStackString(Exception error) {
        StringWriter writer = new StringWriter();
        error.printStackTrace(new PrintWriter(writer));
        return writer.toString();
    }

    /**
     * This method is used to handle bad request
     * 
     * @param servicesException - services exception
     * @return ErrorMessage - error trace message
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = ServicesException.class)
    @ResponseBody
    protected final ErrorMessage handleException(ServicesException servicesException) {
        Logger.logError(StringUtil.constructString(servicesException.getClass().getName(),
                ExceptionConstants.MESSAGE_GENERIC, getErrorStackString(servicesException)));

        return resolver.resolveError(HttpStatus.BAD_REQUEST, servicesException.getMessage());
    }

    /**
     * This method is used to handle internal server error
     * 
     * @param exception- passing exception
     * @return ErrorMessage - error trace message
     */
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(value = Unauthorized.class)
    @ResponseBody
    public ErrorMessage authExceptionHandler(Exception exception) {
        Logger.logError(StringUtil.constructString(exception.getClass().getName(), ExceptionConstants.MESSAGE_GENERIC,
                getErrorStackString(exception)));

        return resolver.resolveError(HttpStatus.UNAUTHORIZED, exception.getMessage());
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(FeignException.NotFound.class)
    @ResponseBody
    public Map<String, Object> handleFeignNotFoundException(FeignException exception, HttpServletResponse response) {
        response.setStatus(exception.status());
        return new JSONObject(exception.contentUTF8()).toMap();
    }

    @ResponseStatus(HttpStatus.NOT_ACCEPTABLE)
    @ExceptionHandler(FeignException.NotAcceptable.class)
    @ResponseBody
    public Map<String, Object> handleFeignNotAcceptableException(FeignException exception,
            HttpServletResponse response) {
        response.setStatus(exception.status());
        return new JSONObject(exception.contentUTF8()).toMap();
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(FeignException.BadRequest.class)
    @ResponseBody
    public Map<String, Object> handleFeignBadRequestException(FeignException exception, HttpServletResponse response) {
        response.setStatus(exception.status());
        return new JSONObject(exception.contentUTF8()).toMap();
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(FeignException.Conflict.class)
    @ResponseBody
    public Map<String, Object> handleFeignConflictException(FeignException exception, HttpServletResponse response) {
        response.setStatus(exception.status());
        return new JSONObject(exception.contentUTF8()).toMap();
    }

}

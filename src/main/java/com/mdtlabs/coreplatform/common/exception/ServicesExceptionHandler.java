package com.mdtlabs.coreplatform.common.exception;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletResponse;
import javax.validation.ConstraintViolationException;

import feign.FeignException;
import org.json.JSONObject;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.HttpClientErrorException.Unauthorized;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.util.StringUtil;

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
     * This method handles the invalid path exception.
     *
     * @param runtimeException - RuntimeException
     * @return Error message
     */
    @ResponseStatus(HttpStatus.PRECONDITION_FAILED)
    @ExceptionHandler(value = InvalidPathException.class)
    @ResponseBody
    public ErrorMessage runtimeExceptionHandler(RuntimeException runtimeException) {
        Logger.logError(StringUtil.constructString(runtimeException.getClass().getName(),
                ExceptionConstants.MESSAGE_GENERIC, getErrorStackString(runtimeException)));

        return resolver.resolveError(HttpStatus.INTERNAL_SERVER_ERROR, runtimeException.getMessage());
    }

    /**
     * Handles the invalid method Argument exception.
     *
     * @param ex      the exception
     * @param headers the headers to be written to the response
     * @param status  the selected response status
     * @param request the current request
     * @return Error message
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers, HttpStatus status, WebRequest request) {
        Logger.logError(StringUtil.constructString(ex.getClass().getName(), ExceptionConstants.MESSAGE_GENERIC,
                getErrorStackString(ex)));
        List<String> rejectedValues = ex.getBindingResult().getAllErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage).toList();
        return handleExceptionInternal(ex, resolver.resolveError(HttpStatus.BAD_REQUEST, rejectedValues.toString()),
                headers, status, request);
    }

    /**
     * This method is used to handle Data Conflict Exception.
     *
     * @param exception DataConflicException
     * @return Error message
     */
    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(value = DataConflictException.class)
    @ResponseBody
    protected final ErrorMessage handleDataConflict(DataConflictException exception) {
        Logger.logError(StringUtil.constructString(exception.getClass().getName(), ExceptionConstants.MESSAGE_GENERIC,
                getErrorStackString(exception)));
        return resolver.resolveError(HttpStatus.CONFLICT, exception.getMessage());
    }

    /**
     * Handles data not acceptable exception.
     *
     * @param exception - DatanotAcceptable Exception
     * @return ErrorMessage
     */
    @ResponseStatus(HttpStatus.NOT_ACCEPTABLE)
    @ExceptionHandler(value = DataNotAcceptableException.class)
    @ResponseBody
    protected final ErrorMessage handleDataNotAcceptable(DataNotAcceptableException exception) {
        Logger.logError(StringUtil.constructString(exception.getClass().getName(),
                ExceptionConstants.MESSAGE_GENERIC, getErrorStackString(exception)));
        return resolver.resolveError(HttpStatus.NOT_ACCEPTABLE, exception.getMessage());
    }


    /**
     * This method handles BadRequest Exception.
     *
     * @param exception - BadRequestException
     * @return ErrorMessage
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = BadRequestException.class)
    @ResponseBody
    protected final ErrorMessage handleBadRequest(BadRequestException exception) {

        Logger.logError(StringUtil.constructString(exception.getClass().getName(), ExceptionConstants.MESSAGE_GENERIC,
                getErrorStackString(exception)));
        return resolver.resolveError(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    /**
     * This method handles DataNotFoundException.
     *
     * @param exception - DataNotFoundException
     * @return
     */
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(value = DataNotFoundException.class)
    @ResponseBody
    protected final ErrorMessage handleDataNotFoundException(DataNotFoundException exception) {
        Logger.logError(StringUtil.constructString(exception.getClass().getName(), ExceptionConstants.MESSAGE_GENERIC,
                getErrorStackString(exception)));
        return resolver.resolveError(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    /**
     * This method handles UnauthorizedException.
     *
     * @param exception - UnauthorizedException
     * @return
     */
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(value = ForbiddenException.class)
    @ResponseBody
    protected final ErrorMessage handleForbiddenException(ForbiddenException exception) {
        Logger.logError(StringUtil.constructString(exception.getClass().getName(), ExceptionConstants.MESSAGE_GENERIC,
                getErrorStackString(exception)));
        return resolver.resolveError(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    /**
     * This method handles TransactionSystemException.
     *
     * @param validationException - TransactionSystemException
     * @return ErrorMessage
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = TransactionSystemException.class)
    @ResponseBody
    public ErrorMessage handleTransactionSystemException(TransactionSystemException validationException) {
        Logger.logError(StringUtil.constructString(validationException.getClass().getName(),
                ExceptionConstants.MESSAGE_GENERIC, getErrorStackString(validationException)));
        return resolver.resolveError(HttpStatus.BAD_REQUEST, validationException.getMessage());
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = ConstraintViolationException.class)
    @ResponseBody
    protected final ErrorMessage handleConstraintViolation(ConstraintViolationException exception) {
        Logger.logError(StringUtil.constructString(exception.getClass().getName(), ExceptionConstants.MESSAGE_GENERIC,
                getErrorStackString(exception)));
        return resolver.resolveError(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    /**
     * <p>
     * The function handles a DataIntegrityViolationException by logging an error message and returning a resolved error
     * message with a specific HTTP status code.
     * </p>
     * @param validationException The parameter "validationException" is an instance of the
     * "DataIntegrityViolationException" class. It is an exception that is thrown when a data integrity violation occurs,
     * such as a unique constraint violation or a foreign key constraint violation.
     * @return The method is returning an instance of the ErrorMessage class.
     */
    @ResponseStatus(HttpStatus.NOT_ACCEPTABLE)
    @ExceptionHandler(value = DataIntegrityViolationException.class)
    @ResponseBody
    public ErrorMessage handleDataIntegrityException(DataIntegrityViolationException validationException) {
        Logger.logError(StringUtil.constructString(validationException.getClass().getName(),
                ExceptionConstants.MESSAGE_GENERIC, getErrorStackString(validationException)));
        return resolver.resolveError(HttpStatus.NOT_ACCEPTABLE, ErrorConstants.INVALID_REQUEST);
    }

    /**
     * This method is responsible for handling all InternalServerError occurs
     * throughout the whole application.
     *
     * @param exception - Exception
     * @return Error Message
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(value = Exception.class)
    @ResponseBody
    public ErrorMessage exceptionHandler(Exception exception) {
        Logger.logError(StringUtil.constructString(exception.getClass().getName(), ExceptionConstants.MESSAGE_GENERIC,
                getErrorStackString(exception)));

        return resolver.resolveError(HttpStatus.INTERNAL_SERVER_ERROR, exception.getMessage());
    }

    /**
     * This method is used to get error stack for an exception.
     *
     * @param error - Exception object
     * @return error Stack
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
    @ExceptionHandler(value = {ServicesException.class,
            SpiceValidation.class})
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

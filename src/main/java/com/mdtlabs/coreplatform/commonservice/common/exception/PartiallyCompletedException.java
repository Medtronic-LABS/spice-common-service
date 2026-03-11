package com.mdtlabs.coreplatform.commonservice.common.exception;

import java.util.List;

/**
 * Exception thrown when an operation completes only partially—e.g. some steps succeeded
 * but a later step failed. The caller is informed with an error code and message.
 */
public class PartiallyCompletedException extends ServicesException {

    private static final long serialVersionUID = 1L;

    /**
     * Constructor with default error code and message.
     */
    public PartiallyCompletedException() {
        this(21011, PartiallyCompletedException.class.getSimpleName());
    }

    /**
     * Constructor with specified error code and default message.
     *
     * @param code Integer value of error code
     */
    public PartiallyCompletedException(final Integer code) {
        this(code, PartiallyCompletedException.class.getSimpleName());
    }

    /**
     * Constructor with specified error code and variable message parameters.
     *
     * @param code   Integer value of error code
     * @param params List of error message parameters
     */
    public PartiallyCompletedException(final Integer code, final String... params) {
        super(code, params);
    }

    /**
     * Constructor with specified error code and message.
     *
     * @param code    Integer value of error code
     * @param message Error message
     */
    public PartiallyCompletedException(final Integer code, final String message) {
        super(code, message);
    }

    /**
     * Constructor with specified error code and list of message parameters.
     *
     * @param code   Integer value of error code
     * @param params List of error message parameters
     */
    public PartiallyCompletedException(final Integer code, final List<String> params) {
        super(code, params);
    }

}

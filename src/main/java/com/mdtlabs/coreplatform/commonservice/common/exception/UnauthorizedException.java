package com.mdtlabs.coreplatform.commonservice.common.exception;

import java.util.List;

/**
 * Exception for unauthorized operations (missing or invalid session context).
 */
public class UnauthorizedException extends ServicesException {

    public UnauthorizedException() {
        this(401, UnauthorizedException.class.getSimpleName());
    }

    public UnauthorizedException(final Integer code) {
        this(code, UnauthorizedException.class.getSimpleName());
    }

    public UnauthorizedException(final Integer code, final String... params) {
        super(code, params);
    }

    public UnauthorizedException(final Integer code, final String message) {
        super(code, message);
    }

    public UnauthorizedException(final Integer code, final List<String> params) {
        super(code, params);
    }
}

package com.mdtlabs.coreplatform.commonservice.common.exception;

import java.util.List;

public class ForbiddenException extends ServicesException {

    public ForbiddenException() {
        this(1001, ForbiddenException.class.getSimpleName());
    }

    public ForbiddenException(final Integer code) {
        this(code, ForbiddenException.class.getSimpleName());
    }

    public ForbiddenException(final Integer code, final String... params) {
        super(code, params);
    }

    public ForbiddenException(final Integer code, final String message) {
        super(code, message);
    }

    public ForbiddenException(final Integer code, final List<String> params) {
        super(code, params);
    }

}
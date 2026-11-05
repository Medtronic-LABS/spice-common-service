package com.mdtlabs.coreplatform.commonservice.common.devicebinding;

import org.springframework.security.core.AuthenticationException;

/**
 * Thrown when a login is refused by device binding (UHIS-3229). Extending {@link AuthenticationException}
 * routes it to the login failure handler. The code and message are fixed on purpose: they must not
 * reveal whether the user or the device is already mapped.
 */
public class DeviceBindingException extends AuthenticationException {

    public static final int CODE = 3020;
    public static final String MESSAGE = "Unable to login from this device. Please contact support.";

    public DeviceBindingException() {
        super(MESSAGE);
    }

    public int getCode() {
        return CODE;
    }
}

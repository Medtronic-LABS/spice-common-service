package com.mdtlabs.coreplatform.commonservice.common.devicebinding;

/**
 * Values stored in {@code device_mapping_audit.action} (UHIS-3229).
 */
public enum DeviceBindingAction {
    LOGIN_REJECTED_USER_MISMATCH,
    LOGIN_REJECTED_DEVICE_MISMATCH,
    LOGIN_REJECTED_INVALID_DEVICE,
    WHITELIST_LOGIN,
    EXEMPT_USER_LOGIN,
    DEVICE_UNBOUND,
    WHITELIST_ADDED,
    WHITELIST_ENABLED,
    WHITELIST_DISABLED
}

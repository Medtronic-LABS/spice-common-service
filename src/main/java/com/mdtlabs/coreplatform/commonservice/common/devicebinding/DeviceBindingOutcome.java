package com.mdtlabs.coreplatform.commonservice.common.devicebinding;

/**
 * Result of {@link DeviceBindingService#validate}: what {@link DeviceBindingService#bind} would do for this
 * login. A rejected login is not an outcome, it throws {@link DeviceBindingException}.
 */
public enum DeviceBindingOutcome {
    /** Exempt user or whitelisted device: no binding is read or written, nothing to bind. */
    SKIP,
    /** The user is already bound to this device; bind only refreshes {@code lastLoggedIn}. */
    ALREADY_BOUND,
    /** The user has no active device and this one is free; bind will create the row. */
    NEEDS_BIND
}

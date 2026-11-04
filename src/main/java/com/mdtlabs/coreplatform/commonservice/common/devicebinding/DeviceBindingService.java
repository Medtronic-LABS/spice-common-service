package com.mdtlabs.coreplatform.commonservice.common.devicebinding;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import jakarta.annotation.PostConstruct;

import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDeviceDetailsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.DeviceDetails;
import com.mdtlabs.coreplatform.commonservice.common.repository.DeviceDetailsBindingRepository;
import com.mdtlabs.coreplatform.commonservice.common.repository.DeviceMappingAuditRepository;
import com.mdtlabs.coreplatform.commonservice.common.repository.DeviceWhitelistRepository;

/**
 * Device binding for login (UHIS-3229): one user = one device. Independent of authentication; called
 * after the credentials have been verified.
 *
 * <p>The binding is the user's active {@code device_details} row. It is written here, in the same
 * transaction as the check: a user with no active row on a free device is bound to it at login. A login
 * from a device that differs from the user's active one, or that is active for another user, is rejected.
 * {@code POST /devicedetails} only updates the metadata of the already-bound row. The partial unique
 * indexes on {@code device_details} (user and device) make this safe under concurrent logins: the loser
 * of a race gets a unique violation and is re-evaluated, then rejected or allowed on the committed state.</p>
 *
 * <p>Device ids are compared trimmed and lower-cased everywhere ({@link #normalizeDeviceId}).</p>
 *
 * <p>Users listed in {@code app.device-binding.exempt-usernames} may log in from any number of devices.</p>
 *
 * <p>Known limitation: {@code ANDROID_ID} is not a hardware identity, so two physical devices that
 * report the same value cannot be told apart.</p>
 */
@Service
public class DeviceBindingService {

    /** Android ID is 16 hex chars; allow a little more but only a safe character set. */
    static final int MAX_DEVICE_ID_LENGTH = 128;
    private static final Pattern DEVICE_ID_PATTERN = Pattern.compile("^[A-Za-z0-9._-]{1," + MAX_DEVICE_ID_LENGTH + "}$");

    private final DeviceDetailsBindingRepository deviceDetailsRepository;
    private final DeviceWhitelistRepository whitelistRepository;
    private final DeviceMappingAuditRepository auditRepository;
    private final DeviceMappingAuditService auditService;
    private final TransactionTemplate transactionTemplate;

    @Value("${app.device-binding.enabled:false}")
    private boolean enabled;

    /** Comma-separated login usernames that may use any number of devices (case-insensitive). */
    @Value("${app.device-binding.exempt-usernames:}")
    private String exemptUsernames;

    public DeviceBindingService(DeviceDetailsBindingRepository deviceDetailsRepository,
                                DeviceWhitelistRepository whitelistRepository,
                                DeviceMappingAuditRepository auditRepository,
                                DeviceMappingAuditService auditService,
                                PlatformTransactionManager transactionManager) {
        this.deviceDetailsRepository = deviceDetailsRepository;
        this.whitelistRepository = whitelistRepository;
        this.auditRepository = auditRepository;
        this.auditService = auditService;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    /**
     * Logs the exempt list at startup so a config change is visible in the deployment logs
     * (the exemption bypasses every check and is configuration only).
     */
    @PostConstruct
    void logConfiguration() {
        Logger.logInfo(String.format("[DeviceBinding] enabled=%s exemptUsernames=[%s]", enabled,
                Objects.isNull(exemptUsernames) ? "" : exemptUsernames.trim()));
    }

    public boolean isEnforcementEnabled() {
        return enabled;
    }

    /**
     * Checks that this user may log in from this device without writing a binding. Callers that must bind
     * only after the whole login succeeded call this first, then {@link #bind}. Rejections are still audited
     * (REQUIRES_NEW), so a rejected login leaves a trace.
     *
     * @param userId   the authenticated user's id
     * @param username the authenticated user's login name (audit)
     * @param deviceId raw {@code X-Device-Id} header value, may be null
     * @return what {@link #bind} would do for this login
     * @throws DeviceBindingException when the login must be rejected; always the same external message.
     *                                Any unexpected error also rejects (fail closed).
     */
    public DeviceBindingOutcome validate(Long userId, String username, String deviceId) {
        try {
            return transactionTemplate.execute(status -> evaluate(userId, username, deviceId));
        } catch (DeviceBindingException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw failClosed(userId, exception);
        }
    }

    /**
     * Binds the device: re-checks and, in the same transaction, creates the user's binding (or refreshes
     * {@code lastLoggedIn} when already bound). The check is repeated because another login may have changed
     * the state since {@link #validate}. The loser of a concurrent race is re-evaluated once on committed state.
     *
     * @return true only if this call created the binding row (so the caller can release it if the login then fails)
     * @throws DeviceBindingException when the login must be rejected; any unexpected error also rejects
     */
    public boolean bind(Long userId, String username, String deviceId) {
        try {
            return bindHandlingRace(userId, username, deviceId);
        } catch (DeviceBindingException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw failClosed(userId, exception);
        }
    }

    /**
     * Runs the bind once. If a concurrent login wins the unique-index race, decides again on the
     * committed state.
     */
    private boolean bindHandlingRace(Long userId, String username, String deviceId) {
        try {
            return Boolean.TRUE.equals(
                    transactionTemplate.execute(status -> bindInTransaction(userId, username, deviceId)));
        } catch (DataIntegrityViolationException _) {
            Logger.logInfo(String.format("[DeviceBinding] Concurrent bind detected userId=%s, re-evaluating", userId));
            return Boolean.TRUE.equals(
                    transactionTemplate.execute(status -> bindInTransaction(userId, username, deviceId)));
        }
    }

    /** Convenience for callers with nothing between the check and the bind: {@link #validate} + {@link #bind} in one transaction. */
    public void validateAndBind(Long userId, String username, String deviceId) {
        bind(userId, username, deviceId);
    }

    /**
     * Compensation for a login that failed after {@link #bind} created the row: deactivates the user's
     * binding and audits it. Best effort, never throws, so it cannot mask the original login failure.
     */
    public void releaseBinding(Long userId, String username) {
        try {
            transactionTemplate.executeWithoutResult(status -> {
                List<DeviceDetails> rows = deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(userId);
                if (rows.isEmpty()) {
                    return;
                }
                String deviceId = rows.stream().map(DeviceDetails::getDeviceId).filter(Objects::nonNull)
                        .findFirst().orElse(null);
                auditRepository.save(DeviceMappingAuditService.build(DeviceBindingAction.DEVICE_UNBOUND, userId,
                        deviceId, username, "released: login failed after device was bound"));
                deviceDetailsRepository.deactivateActiveByUserId(userId);
                Logger.logInfo(String.format("[DeviceBinding] Binding released after failed login userId=%s deviceId=%s",
                        userId, deviceId));
            });
        } catch (RuntimeException exception) {
            Logger.logError(String.format("[DeviceBinding][ALERT] Could not release binding userId=%s: %s",
                    userId, exception.getMessage()));
        }
    }

    private DeviceBindingException failClosed(Long userId, RuntimeException exception) {
        // ALERT marker: this rejects every mobile login if it is a DB outage, so it must page someone.
        Logger.logError(String.format("[DeviceBinding][ALERT] Unexpected error userId=%s, rejecting login: %s",
                userId, exception.getMessage()));
        return new DeviceBindingException();
    }

    private Boolean bindInTransaction(Long userId, String username, String rawDeviceId) {
        DeviceBindingOutcome outcome = evaluate(userId, username, rawDeviceId);
        if (outcome == DeviceBindingOutcome.SKIP) {
            return false;
        }
        String deviceId = normalizeDeviceId(rawDeviceId);
        if (outcome == DeviceBindingOutcome.NEEDS_BIND) {
            DeviceDetails binding = new DeviceDetails();
            binding.setUserId(userId);
            binding.setDeviceId(deviceId);
            // No UserContext exists during login, so BaseEntity cannot fill the NOT NULL audit columns.
            binding.setCreatedBy(userId);
            binding.setUpdatedBy(userId);
            binding.setLastLoggedIn(new Date());
            binding.setActive(true);
            binding.setDeleted(false);
            // Flush so a unique violation surfaces here, inside the transaction, not at commit.
            deviceDetailsRepository.saveAndFlush(binding);
            Logger.logInfo(String.format("[DeviceBinding] Device bound userId=%s deviceId=%s", userId, deviceId));
            return true;
        }
        List<DeviceDetails> userRows = deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(userId);
        DeviceDetails bound = userRows.get(0);
        bound.setLastLoggedIn(new Date());
        deviceDetailsRepository.save(bound);
        return false;
    }

    /** All checks, no binding write. Throws on reject. */
    private DeviceBindingOutcome evaluate(Long userId, String username, String rawDeviceId) {
        if (Objects.isNull(userId)) {
            throw reject(DeviceBindingAction.LOGIN_REJECTED_INVALID_DEVICE, null, null, username, "user id missing");
        }
        String deviceId = normalizeDeviceId(rawDeviceId);
        if (isExemptUser(username)) {
            // Multi-device user: no header required and no mapping checks.
            Logger.logInfo(String.format("[DeviceBinding] Exempt user login userId=%s deviceId=%s", userId, deviceId));
            auditService.recordEvent(DeviceBindingAction.EXEMPT_USER_LOGIN, userId,
                    isValidDeviceId(deviceId) ? deviceId : null, username, null);
            return DeviceBindingOutcome.SKIP;
        }
        if (!isValidDeviceId(deviceId)) {
            throw reject(DeviceBindingAction.LOGIN_REJECTED_INVALID_DEVICE, userId, null, username,
                    invalidDeviceIdReason(deviceId));
        }
        if (isWhitelisted(deviceId)) {
            // Whitelisted: never touches device_details. It bypasses every check, so each use is alerted on.
            Logger.logWarn(String.format("[DeviceBinding][ALERT] WHITELIST_LOGIN userId=%s username=%s deviceId=%s",
                    userId, username, deviceId));
            auditService.recordEvent(DeviceBindingAction.WHITELIST_LOGIN, userId, deviceId, username, null);
            return DeviceBindingOutcome.SKIP;
        }
        List<DeviceDetails> userRows = deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(userId);
        if (userRows.stream().anyMatch(row -> Objects.isNull(row.getDeviceId()) || row.getDeviceId().isBlank())) {
            // An active row without a device id would read as "unbound" and let the binding be moved: data error.
            throw reject(DeviceBindingAction.LOGIN_REJECTED_INVALID_DEVICE, userId, deviceId, username,
                    "active device row without device id");
        }
        if (!userRows.isEmpty() && userRows.stream().noneMatch(row -> deviceId.equalsIgnoreCase(row.getDeviceId()))) {
            throw reject(DeviceBindingAction.LOGIN_REJECTED_USER_MISMATCH, userId, deviceId, username,
                    "user is bound to a different device");
        }
        boolean usedByOtherUser = deviceDetailsRepository.findByDeviceIdIgnoreCaseAndIsActiveTrueAndIsDeletedFalse(deviceId)
                .stream().anyMatch(row -> Objects.isNull(row.getUserId()) || !userId.equals(row.getUserId()));
        if (usedByOtherUser) {
            throw reject(DeviceBindingAction.LOGIN_REJECTED_DEVICE_MISMATCH, userId, deviceId, username,
                    "device is bound to a different user");
        }
        return userRows.isEmpty() ? DeviceBindingOutcome.NEEDS_BIND : DeviceBindingOutcome.ALREADY_BOUND;
    }

    /** Whether the (already normalised) device id is an active whitelist entry. */
    public boolean isWhitelisted(String deviceId) {
        return Objects.nonNull(deviceId) && whitelistRepository.existsByDeviceIdIgnoreCaseAndActiveTrue(deviceId);
    }

    /**
     * Releases a user's device by deactivating their active {@code device_details} rows and audits it
     * in the same transaction. Callers must have authorised the administrator.
     *
     * @return the device id that was released
     * @throws DataNotFoundException when the user has no active device
     */
    @Transactional
    public String unbind(Long userId, String performedBy, String remarks) {
        List<DeviceDetails> rows = deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(userId);
        if (rows.isEmpty()) {
            throw new DataNotFoundException(3011);
        }
        String previousDeviceId = rows.stream().map(DeviceDetails::getDeviceId).filter(Objects::nonNull)
                .findFirst().orElse(null);
        auditRepository.save(DeviceMappingAuditService.build(DeviceBindingAction.DEVICE_UNBOUND, userId,
                previousDeviceId, performedBy, remarks));
        deviceDetailsRepository.deactivateActiveByUserId(userId);
        Logger.logInfo(String.format("[DeviceBinding] Device unbound userId=%s deviceId=%s by=%s",
                userId, previousDeviceId, performedBy));
        return previousDeviceId;
    }

    private boolean isExemptUser(String username) {
        if (Objects.isNull(username) || Objects.isNull(exemptUsernames) || exemptUsernames.isBlank()) {
            return false;
        }
        String candidate = username.trim();
        return Arrays.stream(exemptUsernames.split(","))
                .map(String::trim)
                .anyMatch(entry -> !entry.isEmpty() && entry.equalsIgnoreCase(candidate));
    }

    /**
     * Returns the device the user is currently registered on (their latest active, non-deleted
     * {@code device_details} row). Callers must have authorised the caller.
     *
     * @throws DataNotFoundException when the user has no active device
     */
    @Transactional(readOnly = true)
    public UserDeviceDetailsDTO getActiveDevice(Long userId) {
        DeviceDetails latest = deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(userId).stream()
                .max(Comparator.comparing(DeviceDetails::getId, Comparator.nullsFirst(Comparator.naturalOrder())))
                .orElseThrow(() -> new DataNotFoundException(3011));
        return new UserDeviceDetailsDTO(latest.getName(), latest.getModel(), latest.getType(), latest.getDeviceId());
    }

    /** Trims and lower-cases a device id so comparisons and storage are case-insensitive; null stays null. */
    public static String normalizeDeviceId(String deviceId) {
        return Objects.isNull(deviceId) ? null : deviceId.trim().toLowerCase(Locale.ROOT);
    }

    /** Reason stored on the audit row when {@link #isValidDeviceId} rejects the id. */
    private static String invalidDeviceIdReason(String deviceId) {
        return (Objects.isNull(deviceId) || deviceId.isEmpty())
                ? "device id missing or blank"
                : "device id has invalid format or length";
    }

    /** Validates the format only; callers pass an id already normalised with {@link #normalizeDeviceId}. */
    public static boolean isValidDeviceId(String deviceId) {
        return Objects.nonNull(deviceId) && DEVICE_ID_PATTERN.matcher(deviceId).matches();
    }

    private DeviceBindingException reject(DeviceBindingAction action, Long userId, String deviceId,
                                          String username, String reason) {
        Logger.logInfo(String.format("[DeviceBinding] Login rejected action=%s userId=%s deviceId=%s reason=%s",
                action, userId, deviceId, reason));
        auditService.recordEvent(action, userId, deviceId, username, reason);
        return new DeviceBindingException();
    }
}

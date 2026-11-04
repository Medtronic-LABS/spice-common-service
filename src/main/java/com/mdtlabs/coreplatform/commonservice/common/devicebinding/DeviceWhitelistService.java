package com.mdtlabs.coreplatform.commonservice.common.devicebinding;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.DeviceWhitelist;
import com.mdtlabs.coreplatform.commonservice.common.repository.DeviceMappingAuditRepository;
import com.mdtlabs.coreplatform.commonservice.common.repository.DeviceWhitelistRepository;

/**
 * Administration of {@code device_whitelist} (UHIS-3229). Callers must have authorised the
 * administrator; each change is audited in the same transaction.
 */
@Service
public class DeviceWhitelistService {

    /** Error codes, resolved in user-service error_messages.properties. */
    public static final int INVALID_DEVICE_ID = 3013;
    public static final int ALREADY_WHITELISTED = 3012;
    public static final int WHITELIST_NOT_FOUND = 3014;

    private static final int MAX_DESCRIPTION_LENGTH = 255;

    private final DeviceWhitelistRepository whitelistRepository;
    private final DeviceMappingAuditRepository auditRepository;

    public DeviceWhitelistService(DeviceWhitelistRepository whitelistRepository,
                                  DeviceMappingAuditRepository auditRepository) {
        this.whitelistRepository = whitelistRepository;
        this.auditRepository = auditRepository;
    }

    @Transactional
    public DeviceWhitelist add(String deviceId, String description, String performedBy) {
        String trimmed = DeviceBindingService.normalizeDeviceId(deviceId);
        if (!DeviceBindingService.isValidDeviceId(trimmed)) {
            throw new BadRequestException(INVALID_DEVICE_ID);
        }
        if (whitelistRepository.existsByDeviceIdIgnoreCase(trimmed)) {
            throw new DataConflictException(ALREADY_WHITELISTED);
        }
        DeviceWhitelist entry = new DeviceWhitelist();
        entry.setDeviceId(trimmed);
        entry.setDescription(truncate(description));
        entry.setActive(true);
        entry.setCreatedBy(performedBy);
        DeviceWhitelist saved = whitelistRepository.save(entry);
        auditRepository.save(DeviceMappingAuditService.build(DeviceBindingAction.WHITELIST_ADDED, null,
                trimmed, performedBy, entry.getDescription()));
        Logger.logInfo(String.format("[DeviceBinding] Whitelist add deviceId=%s by=%s", trimmed, performedBy));
        return saved;
    }

    @Transactional(readOnly = true)
    public Page<DeviceWhitelist> list(Boolean active, String search, Pageable pageable) {
        String term = Objects.isNull(search) || search.isBlank() ? null : search.trim();
        return whitelistRepository.search(active, term, pageable);
    }

    @Transactional
    public DeviceWhitelist setActive(Long id, boolean active, String performedBy) {
        DeviceWhitelist entry = whitelistRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException(WHITELIST_NOT_FOUND));
        if (entry.isActive() != active) {
            entry.setActive(active);
            entry = whitelistRepository.save(entry);
            auditRepository.save(DeviceMappingAuditService.build(
                    active ? DeviceBindingAction.WHITELIST_ENABLED : DeviceBindingAction.WHITELIST_DISABLED,
                    null, entry.getDeviceId(), performedBy, null));
            Logger.logInfo(String.format("[DeviceBinding] Whitelist %s deviceId=%s by=%s",
                    active ? "enabled" : "disabled", entry.getDeviceId(), performedBy));
        }
        return entry;
    }

    private String truncate(String description) {
        if (Objects.isNull(description) || description.length() <= MAX_DESCRIPTION_LENGTH) {
            return description;
        }
        return description.substring(0, MAX_DESCRIPTION_LENGTH);
    }
}

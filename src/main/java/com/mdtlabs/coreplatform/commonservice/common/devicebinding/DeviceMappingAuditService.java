package com.mdtlabs.coreplatform.commonservice.common.devicebinding;

import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.DeviceMappingAudit;
import com.mdtlabs.coreplatform.commonservice.common.repository.DeviceMappingAuditRepository;

/**
 * Writes {@code device_mapping_audit} rows in their own {@code REQUIRES_NEW} transaction, so a
 * rejection is recorded even when the surrounding login attempt fails or rolls back (UHIS-3229).
 */
@Service
public class DeviceMappingAuditService {

    private final DeviceMappingAuditRepository auditRepository;

    private final TransactionTemplate newTransaction;

    public DeviceMappingAuditService(DeviceMappingAuditRepository auditRepository,
                                     PlatformTransactionManager transactionManager) {
        this.auditRepository = auditRepository;
        this.newTransaction = new TransactionTemplate(transactionManager);
        this.newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /**
     * Records an event in a new transaction. Never throws: an audit failure is logged and must not
     * change the login decision.
     */
    public void recordEvent(DeviceBindingAction action, Long userId, String deviceId, String performedBy,
                            String remarks) {
        try {
            newTransaction.executeWithoutResult(
                    status -> auditRepository.saveAndFlush(build(action, userId, deviceId, performedBy, remarks)));
        } catch (RuntimeException exception) {
            Logger.logError(String.format("[DeviceBinding] Failed to write audit action=%s userId=%s deviceId=%s: %s",
                    action, userId, deviceId, exception.getMessage()));
        }
    }

    /**
     * Builds an audit row without saving it, for callers that must write it inside their own transaction.
     */
    public static DeviceMappingAudit build(DeviceBindingAction action, Long userId, String deviceId,
                                           String performedBy, String remarks) {
        DeviceMappingAudit audit = new DeviceMappingAudit();
        audit.setAction(action.name());
        audit.setUserId(userId);
        audit.setDeviceId(deviceId);
        audit.setPerformedBy(performedBy);
        audit.setRemarks(remarks);
        return audit;
    }
}

package com.mdtlabs.coreplatform.commonservice.common.devicebinding;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.mdtlabs.coreplatform.commonservice.common.MessageValidator;
import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.DeviceMappingAudit;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.DeviceWhitelist;
import com.mdtlabs.coreplatform.commonservice.common.repository.DeviceMappingAuditRepository;
import com.mdtlabs.coreplatform.commonservice.common.repository.DeviceWhitelistRepository;

/**
 * Unit tests for {@link DeviceWhitelistService} (UHIS-3229).
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DeviceWhitelistServiceTest {

    @Mock
    private DeviceWhitelistRepository whitelistRepository;

    @Mock
    private DeviceMappingAuditRepository auditRepository;

    private MockedStatic<MessageValidator> messageValidator;

    private DeviceWhitelistService service;

    @BeforeEach
    void setUp() {
        messageValidator = Mockito.mockStatic(MessageValidator.class);
        MessageValidator validator = Mockito.mock(MessageValidator.class);
        when(validator.getMessage(anyString(), anyString(), anyString())).thenReturn("message");
        messageValidator.when(MessageValidator::getInstance).thenReturn(validator);
        service = new DeviceWhitelistService(whitelistRepository, auditRepository);
        when(whitelistRepository.save(any(DeviceWhitelist.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void addTrimsSavesActiveEntryAndAudits() {
        DeviceWhitelist saved = service.add("  QA-1 ", "QA phone", "admin");

        assertEquals("qa-1", saved.getDeviceId());
        assertTrue(saved.isActive());
        assertEquals("admin", saved.getCreatedBy());
        ArgumentCaptor<DeviceMappingAudit> audit = ArgumentCaptor.forClass(DeviceMappingAudit.class);
        verify(auditRepository).save(audit.capture());
        assertEquals(DeviceBindingAction.WHITELIST_ADDED.name(), audit.getValue().getAction());
        assertEquals("qa-1", audit.getValue().getDeviceId());
    }

    @Test
    void addRejectsInvalidDeviceId() {
        for (String bad : new String[]{null, "", " ", "bad id", "x".repeat(129)}) {
            assertThrows(BadRequestException.class, () -> service.add(bad, null, "admin"));
        }
        verify(whitelistRepository, never()).save(any());
    }

    @Test
    void addRejectsDuplicate() {
        when(whitelistRepository.existsByDeviceIdIgnoreCase("qa-1")).thenReturn(true);

        assertThrows(DataConflictException.class, () -> service.add("QA-1", null, "admin"));
        verify(whitelistRepository, never()).save(any());
    }

    @Test
    void addTruncatesLongDescription() {
        DeviceWhitelist saved = service.add("QA-1", "d".repeat(400), "admin");

        assertEquals(255, saved.getDescription().length());
    }

    @Test
    void setActiveDisablesAndAudits() {
        DeviceWhitelist entry = new DeviceWhitelist();
        entry.setDeviceId("QA-1");
        entry.setActive(true);
        when(whitelistRepository.findById(5L)).thenReturn(Optional.of(entry));

        DeviceWhitelist result = service.setActive(5L, false, "admin");

        assertFalse(result.isActive());
        ArgumentCaptor<DeviceMappingAudit> audit = ArgumentCaptor.forClass(DeviceMappingAudit.class);
        verify(auditRepository).save(audit.capture());
        assertEquals(DeviceBindingAction.WHITELIST_DISABLED.name(), audit.getValue().getAction());
    }

    @Test
    void setActiveEnablesAndAudits() {
        DeviceWhitelist entry = new DeviceWhitelist();
        entry.setDeviceId("QA-1");
        entry.setActive(false);
        when(whitelistRepository.findById(5L)).thenReturn(Optional.of(entry));

        assertTrue(service.setActive(5L, true, "admin").isActive());
        ArgumentCaptor<DeviceMappingAudit> audit = ArgumentCaptor.forClass(DeviceMappingAudit.class);
        verify(auditRepository).save(audit.capture());
        assertEquals(DeviceBindingAction.WHITELIST_ENABLED.name(), audit.getValue().getAction());
    }

    @Test
    void setActiveWithUnchangedValueIsNoop() {
        DeviceWhitelist entry = new DeviceWhitelist();
        entry.setActive(true);
        when(whitelistRepository.findById(5L)).thenReturn(Optional.of(entry));

        service.setActive(5L, true, "admin");

        verify(whitelistRepository, never()).save(any());
        verify(auditRepository, never()).save(any());
    }

    @Test
    void setActiveUnknownIdThrowsNotFound() {
        when(whitelistRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(DataNotFoundException.class, () -> service.setActive(9L, true, "admin"));
    }

    @AfterEach
    void tearDown() {
        messageValidator.close();
    }
}

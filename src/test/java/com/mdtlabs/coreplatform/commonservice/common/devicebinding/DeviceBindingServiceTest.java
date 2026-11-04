package com.mdtlabs.coreplatform.commonservice.common.devicebinding;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;

import com.mdtlabs.coreplatform.commonservice.common.MessageValidator;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDeviceDetailsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.DeviceDetails;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.DeviceMappingAudit;
import com.mdtlabs.coreplatform.commonservice.common.repository.DeviceDetailsBindingRepository;
import com.mdtlabs.coreplatform.commonservice.common.repository.DeviceMappingAuditRepository;
import com.mdtlabs.coreplatform.commonservice.common.repository.DeviceWhitelistRepository;

/**
 * Unit tests for {@link DeviceBindingService} (UHIS-3229), binding backed by {@code device_details}.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DeviceBindingServiceTest {

    private static final Long USER_ID = 7L;
    private static final String USERNAME = "sk.user";
    private static final String DEVICE = "d101";

    @Mock
    private DeviceDetailsBindingRepository deviceDetailsRepository;

    @Mock
    private DeviceWhitelistRepository whitelistRepository;

    @Mock
    private DeviceMappingAuditRepository auditRepository;

    @Mock
    private DeviceMappingAuditService auditService;

    @Mock
    private PlatformTransactionManager transactionManager;

    private MockedStatic<MessageValidator> messageValidator;

    private DeviceBindingService service;

    @BeforeEach
    void setUp() {
        messageValidator = Mockito.mockStatic(MessageValidator.class);
        MessageValidator validator = Mockito.mock(MessageValidator.class);
        when(validator.getMessage(anyString(), anyString(), anyString())).thenReturn("message");
        messageValidator.when(MessageValidator::getInstance).thenReturn(validator);
        service = new DeviceBindingService(deviceDetailsRepository, whitelistRepository, auditRepository,
                auditService, transactionManager);
        ReflectionTestUtils.setField(service, "enabled", true);
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(any())).thenReturn(List.of());
        when(deviceDetailsRepository.findByDeviceIdIgnoreCaseAndIsActiveTrueAndIsDeletedFalse(any())).thenReturn(List.of());
    }

    private static DeviceDetails row(Long userId, String deviceId) {
        DeviceDetails details = new DeviceDetails();
        details.setUserId(userId);
        details.setDeviceId(deviceId);
        return details;
    }

    private void assertRejected(String deviceId, DeviceBindingAction expectedAction) {
        DeviceBindingException exception = assertThrows(DeviceBindingException.class,
                () -> service.validateAndBind(USER_ID, USERNAME, deviceId));
        assertEquals(DeviceBindingException.MESSAGE, exception.getMessage());
        assertEquals(DeviceBindingException.CODE, exception.getCode());
        verify(auditService).recordEvent(eq(expectedAction), eq(USER_ID), any(), eq(USERNAME), any());
    }

    @Test
    void enforcementFlagIsExposed() {
        assertTrue(service.isEnforcementEnabled());
        ReflectionTestUtils.setField(service, "enabled", false);
        assertFalse(service.isEnforcementEnabled());
    }

    @Test
    void userWithoutActiveRowOnFreeDeviceIsBoundAtLogin() {
        service.validateAndBind(USER_ID, USERNAME, DEVICE);

        verify(auditService, never()).recordEvent(any(), any(), any(), any(), any());
        ArgumentCaptor<DeviceDetails> saved = ArgumentCaptor.forClass(DeviceDetails.class);
        verify(deviceDetailsRepository).saveAndFlush(saved.capture());
        assertEquals(USER_ID, saved.getValue().getUserId());
        assertEquals(DEVICE, saved.getValue().getDeviceId());
        assertEquals(USER_ID, saved.getValue().getCreatedBy());
        assertEquals(USER_ID, saved.getValue().getUpdatedBy());
        assertTrue(saved.getValue().isActive());
        assertFalse(saved.getValue().isDeleted());
        verify(deviceDetailsRepository, never()).deactivateActiveByUserId(any());
    }

    @Test
    void deviceIdIsTrimmedAndLowerCasedBeforeCheckAndBind() {
        service.validateAndBind(USER_ID, USERNAME, "  D101 ");

        ArgumentCaptor<DeviceDetails> saved = ArgumentCaptor.forClass(DeviceDetails.class);
        verify(deviceDetailsRepository).saveAndFlush(saved.capture());
        assertEquals(DEVICE, saved.getValue().getDeviceId());
        verify(whitelistRepository).existsByDeviceIdIgnoreCaseAndActiveTrue(DEVICE);
        verify(deviceDetailsRepository).findByDeviceIdIgnoreCaseAndIsActiveTrueAndIsDeletedFalse(DEVICE);
    }

    @Test
    void upperCaseIdOfAnotherUsersDeviceIsRejected() {
        when(deviceDetailsRepository.findByDeviceIdIgnoreCaseAndIsActiveTrueAndIsDeletedFalse(DEVICE))
                .thenReturn(List.of(row(99L, DEVICE)));

        assertRejected("D101", DeviceBindingAction.LOGIN_REJECTED_DEVICE_MISMATCH);
        verify(deviceDetailsRepository, never()).saveAndFlush(any());
    }

    @Test
    void sameDeviceInDifferentCaseCountsAsBoundDevice() {
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenReturn(List.of(row(USER_ID, "D101")));

        service.validateAndBind(USER_ID, USERNAME, DEVICE);

        verify(deviceDetailsRepository, never()).saveAndFlush(any());
    }

    @Test
    void lostBindRaceIsReEvaluatedAndRejectedWhenOtherUserWon() {
        when(deviceDetailsRepository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("uq"));
        when(deviceDetailsRepository.findByDeviceIdIgnoreCaseAndIsActiveTrueAndIsDeletedFalse(DEVICE))
                .thenReturn(List.of(), List.of(row(99L, DEVICE)));

        assertRejected(DEVICE, DeviceBindingAction.LOGIN_REJECTED_DEVICE_MISMATCH);
        verify(deviceDetailsRepository, times(1)).saveAndFlush(any());
    }

    @Test
    void lostBindRaceIsAllowedWhenSameUserSameDeviceWon() {
        when(deviceDetailsRepository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("uq"));
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenReturn(List.of(), List.of(row(USER_ID, DEVICE)));

        service.validateAndBind(USER_ID, USERNAME, DEVICE);
    }

    @Test
    void lostBindRaceRejectedWhenUserWonOnAnotherDevice() {
        when(deviceDetailsRepository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("uq"));
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenReturn(List.of(), List.of(row(USER_ID, "other")));

        assertRejected(DEVICE, DeviceBindingAction.LOGIN_REJECTED_USER_MISMATCH);
    }

    @Test
    void validateNeverWritesAndReportsNeedsBindForFreeDevice() {
        assertEquals(DeviceBindingOutcome.NEEDS_BIND, service.validate(USER_ID, USERNAME, DEVICE));

        verify(deviceDetailsRepository, never()).saveAndFlush(any());
        verify(deviceDetailsRepository, never()).save(any());
        verify(deviceDetailsRepository, never()).deactivateActiveByUserId(any());
    }

    @Test
    void validateReportsAlreadyBoundWithoutTouchingTheRow() {
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenReturn(List.of(row(USER_ID, DEVICE)));

        assertEquals(DeviceBindingOutcome.ALREADY_BOUND, service.validate(USER_ID, USERNAME, DEVICE));
        verify(deviceDetailsRepository, never()).save(any());
    }

    @Test
    void validateReportsSkipForWhitelistedAndExemptWithoutWriting() {
        when(whitelistRepository.existsByDeviceIdIgnoreCaseAndActiveTrue(DEVICE)).thenReturn(true);
        assertEquals(DeviceBindingOutcome.SKIP, service.validate(USER_ID, USERNAME, DEVICE));

        ReflectionTestUtils.setField(service, "exemptUsernames", USERNAME);
        assertEquals(DeviceBindingOutcome.SKIP, service.validate(USER_ID, USERNAME, null));
        verify(deviceDetailsRepository, never()).saveAndFlush(any());
    }

    @Test
    void validateRejectsWithoutWriting() {
        when(deviceDetailsRepository.findByDeviceIdIgnoreCaseAndIsActiveTrueAndIsDeletedFalse(DEVICE))
                .thenReturn(List.of(row(99L, DEVICE)));

        assertThrows(DeviceBindingException.class, () -> service.validate(USER_ID, USERNAME, DEVICE));
        verify(auditService).recordEvent(eq(DeviceBindingAction.LOGIN_REJECTED_DEVICE_MISMATCH), eq(USER_ID), any(),
                eq(USERNAME), any());
        verify(deviceDetailsRepository, never()).saveAndFlush(any());
    }

    @Test
    void validateFailsClosedOnUnexpectedError() {
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenThrow(new IllegalStateException("db down"));

        assertThrows(DeviceBindingException.class, () -> service.validate(USER_ID, USERNAME, DEVICE));
    }

    @Test
    void bindCreatesTheRowAndReportsItWasNew() {
        assertTrue(service.bind(USER_ID, USERNAME, DEVICE));
        verify(deviceDetailsRepository).saveAndFlush(any());
    }

    @Test
    void bindOnAlreadyBoundDeviceOnlyTouchesAndReportsNotNew() {
        DeviceDetails bound = row(USER_ID, DEVICE);
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID)).thenReturn(List.of(bound));

        assertFalse(service.bind(USER_ID, USERNAME, DEVICE));
        verify(deviceDetailsRepository).save(bound);
        verify(deviceDetailsRepository, never()).saveAndFlush(any());
    }

    @Test
    void bindForWhitelistedDeviceWritesNothingAndReportsNotNew() {
        when(whitelistRepository.existsByDeviceIdIgnoreCaseAndActiveTrue(DEVICE)).thenReturn(true);

        assertFalse(service.bind(USER_ID, USERNAME, DEVICE));
        verify(deviceDetailsRepository, never()).saveAndFlush(any());
    }

    @Test
    void deviceTakenByAnotherUserBetweenValidateAndBindIsRejected() {
        assertEquals(DeviceBindingOutcome.NEEDS_BIND, service.validate(USER_ID, USERNAME, DEVICE));
        when(deviceDetailsRepository.findByDeviceIdIgnoreCaseAndIsActiveTrueAndIsDeletedFalse(DEVICE))
                .thenReturn(List.of(row(99L, DEVICE)));

        assertThrows(DeviceBindingException.class, () -> service.bind(USER_ID, USERNAME, DEVICE));
        verify(deviceDetailsRepository, never()).saveAndFlush(any());
    }

    @Test
    void bindRaceLostTwiceFailsClosed() {
        when(deviceDetailsRepository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("uq"));

        assertThrows(DeviceBindingException.class, () -> service.bind(USER_ID, USERNAME, DEVICE));
        verify(deviceDetailsRepository, times(2)).saveAndFlush(any());
    }

    @Test
    void releaseBindingDeactivatesAndAuditsTheRelease() {
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenReturn(List.of(row(USER_ID, DEVICE)));

        service.releaseBinding(USER_ID, USERNAME);

        verify(auditRepository).save(any(DeviceMappingAudit.class));
        verify(deviceDetailsRepository).deactivateActiveByUserId(USER_ID);
    }

    @Test
    void releaseBindingWithoutRowDoesNothingAndNeverThrows() {
        service.releaseBinding(USER_ID, USERNAME);
        verify(deviceDetailsRepository, never()).deactivateActiveByUserId(any());

        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenThrow(new IllegalStateException("db down"));
        service.releaseBinding(USER_ID, USERNAME);
    }

    @Test
    void repeatLoginOnBoundDeviceIsAllowed() {
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenReturn(List.of(row(USER_ID, DEVICE)));
        when(deviceDetailsRepository.findByDeviceIdIgnoreCaseAndIsActiveTrueAndIsDeletedFalse(DEVICE))
                .thenReturn(List.of(row(USER_ID, DEVICE)));

        service.validateAndBind(USER_ID, USERNAME, DEVICE);

        verify(auditService, never()).recordEvent(any(), any(), any(), any(), any());
    }

    @Test
    void userBoundToAnotherDeviceIsRejected() {
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenReturn(List.of(row(USER_ID, "OTHER")));

        assertRejected(DEVICE, DeviceBindingAction.LOGIN_REJECTED_USER_MISMATCH);
    }

    @Test
    void activeUserRowWithoutDeviceIdIsADataErrorAndRejected() {
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenReturn(List.of(row(USER_ID, null)));

        assertRejected(DEVICE, DeviceBindingAction.LOGIN_REJECTED_INVALID_DEVICE);
        verify(deviceDetailsRepository, never()).saveAndFlush(any());
    }

    @Test
    void deviceActiveForAnotherUserIsRejected() {
        when(deviceDetailsRepository.findByDeviceIdIgnoreCaseAndIsActiveTrueAndIsDeletedFalse(DEVICE))
                .thenReturn(List.of(row(99L, DEVICE)));

        assertRejected(DEVICE, DeviceBindingAction.LOGIN_REJECTED_DEVICE_MISMATCH);
    }

    @Test
    void bothRejectionsShareTheSameExternalMessage() {
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenReturn(List.of(row(USER_ID, "OTHER")));
        DeviceBindingException userMismatch = assertThrows(DeviceBindingException.class,
                () -> service.validateAndBind(USER_ID, USERNAME, DEVICE));

        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID)).thenReturn(List.of());
        when(deviceDetailsRepository.findByDeviceIdIgnoreCaseAndIsActiveTrueAndIsDeletedFalse(DEVICE))
                .thenReturn(List.of(row(99L, DEVICE)));
        DeviceBindingException deviceMismatch = assertThrows(DeviceBindingException.class,
                () -> service.validateAndBind(USER_ID, USERNAME, DEVICE));

        assertEquals(userMismatch.getMessage(), deviceMismatch.getMessage());
        assertEquals(userMismatch.getCode(), deviceMismatch.getCode());
    }

    @Test
    void whitelistedDeviceBypassesDeviceDetailsAndIsAudited() {
        when(whitelistRepository.existsByDeviceIdIgnoreCaseAndActiveTrue(DEVICE)).thenReturn(true);

        service.validateAndBind(USER_ID, USERNAME, DEVICE);

        verifyNoInteractions(deviceDetailsRepository);
        verify(auditService).recordEvent(DeviceBindingAction.WHITELIST_LOGIN, USER_ID, DEVICE, USERNAME, null);
    }

    @Test
    void inactiveWhitelistRowIsTreatedAsNormalDevice() {
        when(whitelistRepository.existsByDeviceIdIgnoreCaseAndActiveTrue(DEVICE)).thenReturn(false);
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenReturn(List.of(row(USER_ID, "OTHER")));

        assertRejected(DEVICE, DeviceBindingAction.LOGIN_REJECTED_USER_MISMATCH);
    }

    @Test
    void missingBlankOrInvalidDeviceIdIsRejectedWithoutTouchingStorage() {
        for (String bad : new String[]{null, "", "   ", "has space", "bad/char", "x".repeat(129)}) {
            DeviceBindingException exception = assertThrows(DeviceBindingException.class,
                    () -> service.validateAndBind(USER_ID, USERNAME, bad));
            assertEquals(DeviceBindingException.CODE, exception.getCode());
        }
        verifyNoInteractions(deviceDetailsRepository, whitelistRepository);
    }

    @Test
    void deviceIdAtMaxLengthIsValid() {
        assertTrue(DeviceBindingService.isValidDeviceId("a".repeat(128)));
        assertFalse(DeviceBindingService.isValidDeviceId("a".repeat(129)));
        assertTrue(DeviceBindingService.isValidDeviceId("abc.DEF_1-2"));
    }

    @Test
    void nullUserIdIsRejected() {
        assertThrows(DeviceBindingException.class, () -> service.validateAndBind(null, USERNAME, DEVICE));
        verifyNoInteractions(deviceDetailsRepository);
    }

    @Test
    void unexpectedRepositoryErrorFailsClosed() {
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenThrow(new IllegalStateException("db down"));

        DeviceBindingException exception = assertThrows(DeviceBindingException.class,
                () -> service.validateAndBind(USER_ID, USERNAME, DEVICE));
        assertEquals(DeviceBindingException.MESSAGE, exception.getMessage());
    }

    @Test
    void exemptUserIsAllowedFromAnyDeviceWithoutHeaderAndIsAudited() {
        ReflectionTestUtils.setField(service, "exemptUsernames", "other.user, SK.User ,qa.tester");
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenReturn(List.of(row(USER_ID, "OTHER")));

        service.validateAndBind(USER_ID, USERNAME, DEVICE);
        service.validateAndBind(USER_ID, USERNAME, null);

        verify(auditService).recordEvent(DeviceBindingAction.EXEMPT_USER_LOGIN, USER_ID, DEVICE, USERNAME, null);
        verify(auditService).recordEvent(DeviceBindingAction.EXEMPT_USER_LOGIN, USER_ID, null, USERNAME, null);
        verifyNoInteractions(deviceDetailsRepository, whitelistRepository);
    }

    @Test
    void exemptListDoesNotExemptOtherUsers() {
        ReflectionTestUtils.setField(service, "exemptUsernames", "someone.else,,  ,sk.user2");
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenReturn(List.of(row(USER_ID, "OTHER")));

        assertRejected(DEVICE, DeviceBindingAction.LOGIN_REJECTED_USER_MISMATCH);
    }

    @Test
    void emptyOrBlankExemptSettingExemptsNobody() {
        for (String setting : new String[]{null, "", "  ", ",,"}) {
            ReflectionTestUtils.setField(service, "exemptUsernames", setting);
            assertThrows(DeviceBindingException.class, () -> service.validateAndBind(USER_ID, USERNAME, null));
        }
    }

    @Test
    void getActiveDeviceReturnsLatestActiveRowFields() {
        DeviceDetails older = row(USER_ID, "OLD");
        older.setId(1L);
        DeviceDetails latest = row(USER_ID, DEVICE);
        latest.setId(2L);
        latest.setName("Galaxy A14");
        latest.setModel("SM-A145F");
        latest.setType("Android");
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenReturn(List.of(latest, older));

        UserDeviceDetailsDTO result = service.getActiveDevice(USER_ID);

        assertEquals("Galaxy A14", result.getName());
        assertEquals("SM-A145F", result.getModel());
        assertEquals("Android", result.getType());
        assertEquals(DEVICE, result.getDeviceId());
    }

    @Test
    void getActiveDeviceWithoutActiveRowThrowsNotFound() {
        assertThrows(DataNotFoundException.class, () -> service.getActiveDevice(USER_ID));
    }

    @Test
    void unbindDeactivatesRowsAndAuditsPreviousDevice() {
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenReturn(List.of(row(USER_ID, DEVICE)));

        String released = service.unbind(USER_ID, "admin", "Phone replaced");

        assertEquals(DEVICE, released);
        ArgumentCaptor<DeviceMappingAudit> audit = ArgumentCaptor.forClass(DeviceMappingAudit.class);
        verify(auditRepository).save(audit.capture());
        assertEquals(DeviceBindingAction.DEVICE_UNBOUND.name(), audit.getValue().getAction());
        assertEquals(USER_ID, audit.getValue().getUserId());
        assertEquals(DEVICE, audit.getValue().getDeviceId());
        assertEquals("admin", audit.getValue().getPerformedBy());
        assertEquals("Phone replaced", audit.getValue().getRemarks());
        verify(deviceDetailsRepository).deactivateActiveByUserId(USER_ID);
    }

    @Test
    void unbindWithoutActiveRowThrowsNotFound() {
        assertThrows(DataNotFoundException.class, () -> service.unbind(USER_ID, "admin", null));
        verify(auditRepository, never()).save(any());
        verify(deviceDetailsRepository, never()).deactivateActiveByUserId(any());
    }

    @Test
    void unbindOfRowWithoutDeviceIdStillDeactivatesAndAuditsNullDevice() {
        when(deviceDetailsRepository.findByUserIdAndIsActiveTrueAndIsDeletedFalse(USER_ID))
                .thenReturn(List.of(row(USER_ID, null)));

        assertNull(service.unbind(USER_ID, "admin", null));
        verify(deviceDetailsRepository).deactivateActiveByUserId(USER_ID);
    }

    @AfterEach
    void tearDown() {
        messageValidator.close();
    }
}

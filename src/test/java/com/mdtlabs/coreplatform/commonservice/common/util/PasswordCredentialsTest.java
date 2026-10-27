package com.mdtlabs.coreplatform.commonservice.common.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordCredentialsTest {
    private static final String WEB = "00" + "ab".repeat(63);
    private static final String MOBILE = "ab".repeat(63);

    @Test void usesArgon2idAndUniqueSaltsWithoutTruncation() {
        User first = new User();
        User second = new User();
        PasswordCredentials.replace(first, WEB, true);
        PasswordCredentials.replace(second, WEB, true);
        assertTrue(first.getPasswordHash().startsWith("$argon2id$"));
        assertNotEquals(first.getPasswordHash(), second.getPasswordHash());
        assertNull(first.getPassword());
        assertTrue(PasswordCredentials.matches(first, WEB));
        assertFalse(PasswordCredentials.matches(first, WEB.substring(0, 126) + "ac"));
        assertFalse(PasswordCredentials.matches(first, first.getPasswordHash()));
    }

    @Test void supportsWebAndMobileLeadingZeroFormattingBeforeAndAfterMigration() {
        User user = new User();
        user.setPassword(MOBILE);
        assertTrue(PasswordCredentials.matches(user, WEB));
        PasswordCredentials.replace(user, WEB, true);
        assertTrue(PasswordCredentials.matches(user, MOBILE));
        assertTrue(PasswordCredentials.matches(user, WEB));
        User webCreated = new User();
        webCreated.setPassword(WEB);
        assertTrue(PasswordCredentials.matches(webCreated, MOBILE));
        PasswordCredentials.replace(webCreated, MOBILE, true);
        assertTrue(PasswordCredentials.matches(webCreated, WEB));
    }

    @Test void neverFallsBackToLegacyWhenHashExists() {
        User user = new User();
        PasswordCredentials.replace(user, WEB, true);
        user.setPassword("wrong-password");
        assertFalse(PasswordCredentials.matches(user, "wrong-password"));
        user.setPasswordHash("broken");
        assertFalse(PasswordCredentials.matches(user, "wrong-password"));
    }

    @Test void supportsCompatibilityStageButNeverDowngradesMigratedAccounts() {
        User user = new User();
        assertFalse(PasswordCredentials.hasPassword(user));
        PasswordCredentials.replace(user, WEB, false);
        assertEquals(WEB, user.getPassword());
        assertNull(user.getPasswordHash());
        PasswordCredentials.replace(user, WEB, true);
        PasswordCredentials.replace(user, MOBILE, false);
        assertNull(user.getPassword());
        assertTrue(PasswordCredentials.hasPassword(user));
        assertTrue(PasswordCredentials.matches(user, WEB));
        assertFalse(PasswordCredentials.matches(user, null));
        assertFalse(PasswordCredentials.matches(user, ""));
        assertFalse(PasswordCredentials.matches(user, "a".repeat(129)));
    }

    @Test void padsOddLengthHexFromMobile() {
        String web = "0a" + "cd".repeat(63);
        String mobile = web.substring(1);
        User user = new User();
        PasswordCredentials.replace(user, web, true);
        assertTrue(PasswordCredentials.matches(user, mobile));
        assertEquals(web, PasswordCredentials.canonicalize(mobile));
        assertEquals("NotHex!", PasswordCredentials.canonicalize("NotHex!"));
    }

    @Test void doesNotSerializePasswordHashOrToString() throws Exception {
        User user = new User();
        user.setPasswordHash("stored-secret");
        String json = new ObjectMapper().writeValueAsString(user);
        assertFalse(json.contains("stored-secret"));
        assertFalse(json.contains("passwordHash"));
        user.setPassword("legacy-secret");
        assertFalse(new ObjectMapper().writeValueAsString(user).contains("legacy-secret"));
        assertFalse(user.toString().contains("legacy-secret"));
        assertFalse(user.toString().contains("stored-secret"));
    }
}

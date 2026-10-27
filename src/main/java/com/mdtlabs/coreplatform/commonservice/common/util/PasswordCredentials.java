package com.mdtlabs.coreplatform.commonservice.common.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.regex.Pattern;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;

/** Server-side storage of the existing web/mobile HMAC-SHA512 credential. */
public final class PasswordCredentials {
    // Argon2id: 19 MiB, two iterations, one lane; benchmark before production activation.
    private static final PasswordEncoder ENCODER = new Argon2PasswordEncoder(16, 32, 1, 19456, 2);

    private static final int MAX_LENGTH = 128;
    private static final Pattern HEX = Pattern.compile("[0-9a-f]+");

    private PasswordCredentials() { }

    public static PasswordEncoder encoder() {
        return ENCODER;
    }

    public static boolean hasPassword(User user) {
        return user.getPasswordHash() != null || (user.getPassword() != null && !user.getPassword().isBlank());
    }

    public static boolean isAcceptable(String submitted) {
        return submitted != null && !submitted.isBlank() && submitted.length() <= MAX_LENGTH;
    }

    public static boolean matches(User user, String submitted) {
        if (!isAcceptable(submitted)) {
            return false;
        }
        if (user.getPasswordHash() != null) {
            try {
                return ENCODER.matches(canonicalize(submitted), user.getPasswordHash());
            } catch (IllegalArgumentException exception) {
                return false; // Corrupt/unknown hashes never fall back to legacy credentials.
            }
        }
        return user.getPassword() != null && MessageDigest.isEqual(
                canonicalize(submitted).getBytes(StandardCharsets.UTF_8),
                canonicalize(user.getPassword()).getBytes(StandardCharsets.UTF_8));
    }

    public static void replace(User user, String submitted, boolean hashingEnabled) {
        if (!isAcceptable(submitted)) {
            throw new IllegalArgumentException("Invalid credential");
        }
        // Turning off migration must never downgrade an already migrated account.
        if (hashingEnabled || user.getPasswordHash() != null) {
            user.setPasswordHash(ENCODER.encode(canonicalize(submitted)));
            user.setPassword(null);
        } else {
            user.setPassword(submitted);
        }
    }

    /** Android BigInteger formatting drops leading zero digits (nibbles); web retains them. */
    public static String canonicalize(String submitted) {
        if (submitted.length() < MAX_LENGTH && HEX.matcher(submitted).matches()) {
            return "0".repeat(MAX_LENGTH - submitted.length()) + submitted;
        }
        return submitted;
    }
}

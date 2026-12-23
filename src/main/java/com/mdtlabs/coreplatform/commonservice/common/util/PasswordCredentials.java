package com.mdtlabs.coreplatform.commonservice.common.util;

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
        String password = user.getPassword();
        return user.getPasswordHash() != null || (password != null && !password.isBlank());
    }

    public static boolean isAcceptable(String submitted) {
        return submitted != null && !submitted.isBlank() && submitted.length() <= MAX_LENGTH;
    }

    public static boolean matches(User user, String submitted) {
        if (!isAcceptable(submitted)) {
            return false;
        }
        // Only the Argon2id hash is checked. The legacy encrypted column is no longer loaded
        // (UHIS-3487); accounts without a hash must be migrated or reset.
        if (user.getPasswordHash() == null) {
            return false;
        }
        try {
            return ENCODER.matches(canonicalize(submitted), user.getPasswordHash());
        } catch (IllegalArgumentException _) {
            return false; // Corrupt/unknown hashes are rejected.
        }
    }

    /**
     * Always stores the credential as an Argon2id hash. {@code hashingEnabled} is no longer
     * consulted (the legacy encrypted column is not persisted any more, UHIS-3487); the parameter
     * is kept only so existing callers compile unchanged.
     */
    public static void replace(User user, String submitted, boolean hashingEnabled) {
        if (!isAcceptable(submitted)) {
            throw new IllegalArgumentException("Invalid credential");
        }
        user.setPasswordHash(ENCODER.encode(canonicalize(submitted)));
        user.setPassword(null);
    }

    /** Android BigInteger formatting drops leading zero digits (nibbles); web retains them. */
    public static String canonicalize(String submitted) {
        if (submitted.length() < MAX_LENGTH && HEX.matcher(submitted).matches()) {
            return "0".repeat(MAX_LENGTH - submitted.length()) + submitted;
        }
        return submitted;
    }
}

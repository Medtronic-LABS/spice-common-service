package com.mdtlabs.coreplatform.commonservice.common.util;

import java.util.regex.Pattern;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Fails startup when {@code PASSWORD_COLUMN_KEY} is missing, blank, or contains a character that
 * would break how it's delivered to Postgres.
 * <p>
 * The key is sent as a libpq startup-packet option ({@code data-source-properties.options: "-c
 * app.pwd_key=<key>"}, a pgjdbc connection property, not a SQL statement). libpq's {@code options}
 * string is whitespace-separated {@code -c name=value} pairs, with {@code \} as its own escape
 * character - so the two characters that actually matter here are whitespace (would truncate the
 * value and could inject a second, unintended {@code -c} option) and backslash (libpq's escape
 * character in that string). Everything else passes through as a literal value, so this is
 * deliberately a deny-list of just those two, not an allow-list: an allow-list of "safe-looking"
 * characters (e.g. assuming the key is always base64) risks rejecting a legitimate key that simply
 * wasn't generated that way.
 * </p>
 * <p>
 * Gated on {@code app.password-column-key.validation-enabled} rather than being a plain
 * {@code @Component}: every service in this codebase does {@code @ComponentScan("com.mdtlabs.coreplatform")},
 * so an unconditional {@code @Component} here gets picked up by every consumer of common-service,
 * including ones that never load the {@code User} entity and never set {@code PASSWORD_COLUMN_KEY}
 * (e.g. spice-service, cql-service, fhir-mapper) - which would otherwise crash-loop on a key they
 * don't use. Only the services that actually load {@code User} set this flag to {@code true}.
 * </p>
 */
@Component
@ConditionalOnProperty(name = "app.password-column-key.validation-enabled", havingValue = "true")
public class PasswordColumnKeyStartupValidator {

    private static final Pattern DISALLOWED_CHARSET = Pattern.compile("[\\s\\\\]");

    @Value("${PASSWORD_COLUMN_KEY:}")
    private String passwordColumnKey;

    @PostConstruct
    public void validate() {
        if (passwordColumnKey == null || passwordColumnKey.isBlank()) {
            throw new IllegalStateException("PASSWORD_COLUMN_KEY is missing or blank");
        }
        if (DISALLOWED_CHARSET.matcher(passwordColumnKey).find()) {
            throw new IllegalStateException("PASSWORD_COLUMN_KEY contains whitespace or a backslash");
        }
    }
}

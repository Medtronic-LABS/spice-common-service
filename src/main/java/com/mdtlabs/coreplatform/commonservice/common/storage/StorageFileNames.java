package com.mdtlabs.coreplatform.commonservice.common.storage;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

import com.mdtlabs.coreplatform.commonservice.common.Constants;

/**
 * Cleans names and builds object keys for files written to object storage.
 * <p>
 * Moved from spice-service's {@code AnalyticsFileNames} (UHIS-3757); the analytics-specific
 * fallback name and extension are now parameters.
 * </p>
 */
public final class StorageFileNames {

    private static final String UNSAFE_CHARACTERS = "[^a-zA-Z0-9._-]";

    private static final String SAFE_REPLACEMENT = "_";

    private static final DateTimeFormatter DATE_FOLDER_FORMATTER = DateTimeFormatter
            .ofPattern(Constants.STORAGE_DATE_FOLDER_FORMAT, Locale.ROOT);

    private StorageFileNames() {
    }

    /**
     * Replaces every character outside letters, digits, {@code .}, {@code _} and {@code -} with
     * {@code _}. Does not strip path components; use {@link #sanitize} for client filenames.
     *
     * @param value the value to clean, may be null
     * @return the cleaned value, or an empty string for null
     */
    public static String clean(String value) {
        return value == null ? "" : value.replaceAll(UNSAFE_CHARACTERS, SAFE_REPLACEMENT);
    }

    /**
     * Returns a basename-only, character-safe object name. Path components such as {@code ../}
     * are stripped. If the result is empty or unsafe, a generated name
     * {@code <fallbackPrefix><uuid><fallbackExtension>} is used instead of the client value.
     *
     * @param originalFilename  the client-supplied filename, may be null
     * @param fallbackPrefix    prefix of the generated name
     * @param fallbackExtension extension of the generated name, including the dot
     * @return a safe object name that never contains directory separators
     */
    public static String sanitize(String originalFilename, String fallbackPrefix, String fallbackExtension) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return generatedName(fallbackPrefix, fallbackExtension);
        }
        Path fileName = Path.of(originalFilename).getFileName();
        if (fileName == null) {
            return generatedName(fallbackPrefix, fallbackExtension);
        }
        String base = fileName.toString();
        if (base.isBlank() || ".".equals(base) || "..".equals(base)) {
            return generatedName(fallbackPrefix, fallbackExtension);
        }
        String sanitized = clean(base);
        if (sanitized.isBlank() || isDotsAndUnderscoresOnly(sanitized)) {
            return generatedName(fallbackPrefix, fallbackExtension);
        }
        return sanitized;
    }

    /**
     * Removes a trailing {@code .gz} (case-insensitive) from an already sanitized object name. If
     * no extension is left, {@code defaultExtension} is added. Falls back to a generated name if
     * nothing meaningful remains.
     *
     * @param objectName       sanitized object name
     * @param defaultExtension extension added when none is left, including the dot
     * @param fallbackPrefix   prefix of the generated fallback name
     * @return the name without the gzip suffix
     */
    public static String stripGzipSuffix(String objectName, String defaultExtension, String fallbackPrefix) {
        String suffix = Constants.GZIP_EXTENSION;
        if (objectName == null || objectName.length() < suffix.length()
                || !objectName.regionMatches(true, objectName.length() - suffix.length(), suffix, 0,
                suffix.length())) {
            return objectName;
        }
        String stripped = objectName.substring(0, objectName.length() - suffix.length());
        if (stripped.isBlank() || isDotsAndUnderscoresOnly(stripped)) {
            return generatedName(fallbackPrefix, defaultExtension);
        }
        return stripped.lastIndexOf('.') > 0 ? stripped : stripped + defaultExtension;
    }

    /**
     * Joins a folder prefix with an object name, inserting a slash when needed.
     *
     * @param folder     configured folder, may be null or empty
     * @param objectName sanitized object name
     * @return the full object key
     */
    public static String objectPath(String folder, String objectName) {
        if (folder == null || folder.isBlank()) {
            return objectName;
        }
        return folder.endsWith("/") ? folder.concat(objectName) : folder.concat("/").concat(objectName);
    }

    /**
     * Builds the object key {@code <folder>/YYYY/MM/DD/<objectName>} for the given date. A null or
     * blank folder yields {@code YYYY/MM/DD/<objectName>}.
     *
     * @param folder     configured folder, may be null or empty
     * @param date       the date used for the year/month/day sub-folders
     * @param objectName sanitized object name
     * @return the full object key including the date folders
     */
    public static String objectPath(String folder, LocalDate date, String objectName) {
        return objectPath(objectPath(folder, date.format(DATE_FOLDER_FORMATTER)), objectName);
    }

    private static String generatedName(String prefix, String extension) {
        return prefix + UUID.randomUUID() + extension;
    }

    private static boolean isDotsAndUnderscoresOnly(String value) {
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if (character != '.' && character != '_') {
                return false;
            }
        }
        return true;
    }
}

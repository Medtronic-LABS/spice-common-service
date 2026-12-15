package com.mdtlabs.coreplatform.commonservice.common.logger;

import org.springframework.boot.json.JsonWriter.Members;
import org.springframework.boot.json.JsonWriter.ValueProcessor;
import org.springframework.boot.logging.structured.StructuredLoggingJsonMembersCustomizer;

/**
 * <p>
 * Caps the JSON {@code message} and {@code error.message} fields at {@value #MAX_MESSAGE_LENGTH} characters, so that one
 * oversized log call cannot produce a multi-kilobyte ELK document (UHIS-3151).
 * </p>
 */
public class MessageTruncatingJsonCustomizer implements StructuredLoggingJsonMembersCustomizer<Object> {

    static final int MAX_MESSAGE_LENGTH = 8192;
    static final String TRUNCATED_SUFFIX = "...[truncated]";

    @Override
    public void customize(Members<Object> members) {
        // "error.message" is the exception's message (it can be a whole HTTP error body), so it gets the same cap
        // as the log message. The stack trace has its own cap (see LoggingDefaultsEnvironmentPostProcessor).
        members.applyingValueProcessor(ValueProcessor.of(String.class, MessageTruncatingJsonCustomizer::truncate)
                .whenHasPath("message"));
        members.applyingValueProcessor(ValueProcessor.of(String.class, MessageTruncatingJsonCustomizer::truncate)
                .whenHasPath("error.message"));
    }

    static String truncate(String message) {
        return message == null || message.length() <= MAX_MESSAGE_LENGTH ? message
                : message.substring(0, MAX_MESSAGE_LENGTH) + TRUNCATED_SUFFIX;
    }
}

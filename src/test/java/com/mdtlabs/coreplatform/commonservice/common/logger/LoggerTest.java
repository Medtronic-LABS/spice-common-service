package com.mdtlabs.coreplatform.commonservice.common.logger;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;

import org.junit.jupiter.api.Test;

import com.mdtlabs.coreplatform.commonservice.common.Constants;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * <p>
 * Exercises the two defects the ticket called out on {@link Logger}: {@code getPrefix()} no longer
 * leaves a literal {@code {1}} in every line (a missing {@code MessageFormat} argument), and
 * {@link Logger#logError(String, String)} writes one ELK event instead of two.
 * </p>
 */
class LoggerTest {

    @Test
    void logError_withMessage_doesNotLeaveALiteralPlaceholder() {
        List<ILoggingEvent> events = captureErrorLogs(() -> Logger.logError("boom"));

        assertEquals(1, events.size(), events.toString());
        String formatted = events.get(0).getFormattedMessage();
        assertFalse(formatted.contains("{1}"), formatted);
        assertTrue(formatted.contains("boom"), formatted);
    }

    @Test
    void logError_withCodeAndMessage_emitsExactlyOneEvent() {
        List<ILoggingEvent> events = captureErrorLogs(() -> Logger.logError("404", "Not Found"));

        assertEquals(1, events.size(), events.toString());
        String formatted = events.get(0).getFormattedMessage();
        assertTrue(formatted.contains("Error Code : 404"), formatted);
        assertTrue(formatted.contains("Not Found"), formatted);
    }

    /**
     * Attaches a throwaway appender to {@link BaseLogger}'s shared {@code "Logger"}-named Logback
     * logger for the duration of {@code action}, capturing every ERROR-level event it emits.
     */
    private List<ILoggingEvent> captureErrorLogs(Runnable action) {
        ch.qos.logback.classic.Logger logbackLogger =
                (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(Constants.LOGGER);
        List<ILoggingEvent> events = new CopyOnWriteArrayList<>();
        AppenderBase<ILoggingEvent> appender = new AppenderBase<>() {
            @Override
            protected void append(ILoggingEvent event) {
                if (ch.qos.logback.classic.Level.ERROR.equals(event.getLevel())) {
                    events.add(event);
                }
            }
        };
        appender.setName("capturing-" + UUID.randomUUID());
        appender.start();
        logbackLogger.addAppender(appender);
        try {
            action.run();
        } finally {
            logbackLogger.detachAppender(appender);
            appender.stop();
        }
        return events;
    }
}

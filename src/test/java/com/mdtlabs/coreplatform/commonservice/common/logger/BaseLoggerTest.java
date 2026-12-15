package com.mdtlabs.coreplatform.commonservice.common.logger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class BaseLoggerTest {

    private final ListAppender<ILoggingEvent> appender = new ListAppender<>();
    // logback treats '$' as a hierarchy separator, so BaseLoggerTest$Caller's events also reach this logger
    private final ch.qos.logback.classic.Logger testLogger =
            (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(BaseLoggerTest.class);

    @BeforeEach
    void attach() {
        appender.start();
        testLogger.setLevel(Level.DEBUG);
        testLogger.addAppender(appender);
    }

    @AfterEach
    void detach() {
        testLogger.detachAppender(appender);
        testLogger.setLevel(null);
    }

    private ILoggingEvent onlyEvent() {
        assertEquals(1, appender.list.size());
        return appender.list.get(0);
    }

    @Test
    void logsUnderCallingClassWithoutPrefix() {
        Logger.logInfo("hello");

        ILoggingEvent event = onlyEvent();
        assertEquals(BaseLoggerTest.class.getName(), event.getLoggerName());
        assertEquals("hello", event.getFormattedMessage());
    }

    @Test
    void lambdaCallerResolvesToEnclosingClass() {
        Runnable runnable = () -> Logger.logWarn("from lambda");
        runnable.run();

        assertEquals(BaseLoggerTest.class.getName(), onlyEvent().getLoggerName());
    }

    @Test
    void nestedClassCallerGetsItsOwnLogger() {
        Caller.log();

        assertEquals(Caller.class.getName(), onlyEvent().getLoggerName());
    }

    @Test
    void perClassLevelIsHonoured() {
        testLogger.setLevel(Level.WARN);

        Logger.logInfo("suppressed");
        Logger.logDebug("suppressed", String.class);

        assertEquals(0, appender.list.size());
    }

    @Test
    void messageWithClassAndThrowableAreKept() {
        Logger.logInfo("saved", String.class);
        Logger.logError("failed", new IllegalStateException("cause"));

        assertEquals("saved - String", appender.list.get(0).getFormattedMessage());
        assertEquals("failed", appender.list.get(1).getFormattedMessage());
        assertNotNull(appender.list.get(1).getThrowableProxy());
    }

    static class Caller {
        static void log() {
            Logger.logInfo("nested");
        }
    }
}

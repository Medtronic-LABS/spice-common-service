package com.mdtlabs.coreplatform.commonservice.common.logger;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.logging.LoggingInitializationContext;
import org.springframework.boot.logging.logback.LogbackLoggingSystem;
import org.springframework.mock.env.MockEnvironment;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.util.ContextInitializer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Boots uhis-logback-base.xml through Spring Boot's real LogbackLoggingSystem (as a service
 * would) and checks what actually reaches stdout.
 */
class UhisLogbackBaseSmokeTest {

    private final PrintStream originalOut = System.out;
    private LogbackLoggingSystem loggingSystem;

    @AfterEach
    void restoreLogging() throws Exception {
        System.setOut(originalOut);
        MDC.clear();
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
        loggingSystem.cleanUp();
        context.reset();
        new ContextInitializer(context).autoConfig();
    }

    private String runWithProfiles(Runnable logging, String... profiles) {
        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("spring.application.name", "smoke-service");
        environment.setActiveProfiles(profiles);
        new LoggingDefaultsEnvironmentPostProcessor().postProcessEnvironment(environment, new SpringApplication());

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
        loggingSystem = new LogbackLoggingSystem(getClass().getClassLoader());
        loggingSystem.beforeInitialize();
        loggingSystem.initialize(new LoggingInitializationContext(environment), "classpath:uhis-logback-smoke.xml", null);

        logging.run();
        ((LoggerContext) LoggerFactory.getILoggerFactory()).stop(); // flushes the AsyncAppender
        return out.toString(StandardCharsets.UTF_8);
    }

    private static Exception deepException() {
        try {
            recurse(120);
            throw new AssertionError("unreachable");
        } catch (IllegalStateException e) {
            return new RuntimeException("wrapper", e);
        }
    }

    private static void recurse(int depth) {
        if (depth == 0) {
            throw new IllegalStateException("root cause");
        }
        recurse(depth - 1);
    }

    @Test
    void defaultProfileWritesEcsJsonWithCappedStackMessageAndMdc() throws Exception {
        String output = runWithProfiles(() -> {
            MDC.put(MdcFilter.TRACE_ID, "trace-abc");
            MDC.put(MdcFilter.USER_ID, "42");
            MDC.put(MdcFilter.TENANT_ID, "7");
            Logger.logError("x".repeat(20_000), deepException());
        });

        String[] lines = output.strip().split("\n");
        assertEquals(1, lines.length, "one event per line, stack trace included: " + output);
        JsonNode json = new ObjectMapper().readTree(lines[0]);

        assertEquals("ERROR", json.at("/log/level").asText(), output);
        assertEquals(UhisLogbackBaseSmokeTest.class.getName(), json.at("/log/logger").asText());
        assertEquals("smoke-service", json.at("/service/name").asText());
        assertEquals("trace-abc", json.get("traceId").asText());
        assertEquals("42", json.get("userId").asText());
        assertEquals("7", json.get("tenantId").asText());

        String message = json.get("message").asText();
        assertEquals(MessageTruncatingJsonCustomizer.MAX_MESSAGE_LENGTH + MessageTruncatingJsonCustomizer.TRUNCATED_SUFFIX.length(),
                message.length());
        assertTrue(message.endsWith(MessageTruncatingJsonCustomizer.TRUNCATED_SUFFIX));

        String stackTrace = json.at("/error/stack_trace").asText();
        assertTrue(stackTrace.startsWith("java.lang.IllegalStateException: root cause"), "root cause first: " + stackTrace);
        long frames = stackTrace.lines().filter(line -> line.strip().startsWith("at ")).count();
        // root cause + wrapper: 30 frames per throwable, and the whole trace is capped at 4096 characters
        // (about 30 frames in total across the cause chain); uncapped the root alone has 120+
        assertTrue(stackTrace.length() <= 4096, "length=" + stackTrace.length());
        assertTrue(frames <= 40, "frames=" + frames + "\n" + stackTrace);
        assertTrue(frames >= 20, "frames=" + frames);
        assertFalse(output.contains("\u001B["), "no ANSI");
    }

    @Test
    void localProfileWritesPlainTextWithoutAnsi() {
        String output = runWithProfiles(() -> {
            MDC.put(MdcFilter.TRACE_ID, "trace-local");
            Logger.logInfo("plain line");
        }, "local");

        assertFalse(output.startsWith("{"), output);
        assertTrue(output.contains("INFO"), output);
        assertTrue(output.contains("[traceId=trace-local]"), output);
        assertTrue(output.contains(UhisLogbackBaseSmokeTest.class.getSimpleName()), output);
        assertTrue(output.contains("plain line"), output);
        assertFalse(output.contains("\u001B["), "no ANSI: " + output);
    }

    /** A very large exception message (e.g. an HTTP error body) must not make the JSON line unbounded. */
    @Test
    void hugeExceptionMessageIsCappedLikeTheLogMessage() throws Exception {
        String output = runWithProfiles(() ->
                Logger.logError("short message", new IllegalStateException("y".repeat(50_000))));

        String[] lines = output.strip().split("\n");
        assertEquals(1, lines.length, "still one event per line");
        JsonNode json = new ObjectMapper().readTree(lines[0]);

        assertEquals("short message", json.get("message").asText(), "a normal message is left alone");
        assertEquals("java.lang.IllegalStateException", json.at("/error/type").asText());
        String errorMessage = json.at("/error/message").asText();
        assertTrue(errorMessage.length() <= MessageTruncatingJsonCustomizer.MAX_MESSAGE_LENGTH
                + MessageTruncatingJsonCustomizer.TRUNCATED_SUFFIX.length(), "error.message length=" + errorMessage.length());
        assertTrue(errorMessage.endsWith(MessageTruncatingJsonCustomizer.TRUNCATED_SUFFIX));
        String stackTrace = json.at("/error/stack_trace").asText();
        assertTrue(stackTrace.startsWith("java.lang.IllegalStateException: yyy"), "stack trace still starts with the exception");
        assertTrue(stackTrace.length() <= 4096, "stack trace stays within its own cap, length=" + stackTrace.length());
    }

    @Test
    void shortExceptionMessageIsNotTruncated() throws Exception {
        String output = runWithProfiles(() -> Logger.logError("m", new IllegalStateException("short reason")));

        JsonNode json = new ObjectMapper().readTree(output.strip());

        assertEquals("short reason", json.at("/error/message").asText());
        assertTrue(json.at("/error/stack_trace").asText().startsWith("java.lang.IllegalStateException: short reason"));
    }
}

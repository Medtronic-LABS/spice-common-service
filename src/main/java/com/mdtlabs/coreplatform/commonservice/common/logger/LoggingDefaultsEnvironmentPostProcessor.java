package com.mdtlabs.coreplatform.commonservice.common.logger;

import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

/**
 * <p>
 * Adds the JSON log defaults used by {@code uhis-logback-base.xml} (UHIS-3151).
 * {@code StructuredLogEncoder} reads its stack-trace and customizer settings from the Spring
 * Environment, not from the logback XML, so they are set here. The source is added last, so
 * application.yml or {@code LOGGING_STRUCTURED_JSON_*} env vars still override it. It runs
 * before logging is initialised (registered in META-INF/spring.factories).
 * </p>
 */
public class LoggingDefaultsEnvironmentPostProcessor implements EnvironmentPostProcessor {

    static final String SOURCE_NAME = "uhisLoggingDefaults";

    static final Map<String, Object> DEFAULTS = Map.of(
            "logging.structured.json.stacktrace.root", "first",
            "logging.structured.json.stacktrace.max-throwable-depth", "30",
            // Frames per throwable are capped above; this caps the whole trace (all causes), ~30 frames in total.
            "logging.structured.json.stacktrace.max-length", "4096",
            "logging.structured.json.customizer", MessageTruncatingJsonCustomizer.class.getName());

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        environment.getPropertySources().addLast(new MapPropertySource(SOURCE_NAME, DEFAULTS));
    }
}

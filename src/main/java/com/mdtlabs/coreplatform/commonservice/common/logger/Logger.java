package com.mdtlabs.coreplatform.commonservice.common.logger;

/**
 * <p>
 * Static logging wrapper. Each call is logged under the calling class's logger (see
 * {@link BaseLogger#logger()}), so package-level LOGGING_LEVEL_* overrides apply. User and trace
 * identity come from the MDC ({@code traceId}, {@code userId}, {@code tenantId}; see
 * {@link MdcFilter}) instead of a username prefix in the message text (UHIS-3151).
 * </p>
 *
 * @author Karthick Murugesan created on Jan 11, 2024
 *
 */
public class Logger extends BaseLogger {

    private static final String MESSAGE_CLASS = "{} - {}";
    private static final String ERROR_CODE_MESSAGE = "Error Code : {} - {}";

    /**
     * <p>
     * This method is used to log debug part.
     * </p>
     *
     * @param message - content of log
     * @param aClass  - entity class
     */
    public static void logDebug(String message, Class<?> aClass) {
        org.slf4j.Logger log = logger();
        if (log.isDebugEnabled()) {
            log.debug(MESSAGE_CLASS, message, aClass.getSimpleName());
        }
    }

    /**
     * <p>
     * This method is used to log debug part.
     * </p>
     *
     * @param message - content of log
     */
    public static void logDebug(String message) {
        logger().debug(message);
    }

    /**
     * <p>
     * This method is used to log error part.
     * </p>
     *
     * @param message - content of log
     */
    public static void logError(String message) {
        logger().error(message);
    }

    /**
     * <p>
     * This method is used to log error part with code.
     * </p>
     *
     * @param statusCode - code of error on status
     * @param message    - content of log
     */
    public static void logError(String statusCode, String message) {
        org.slf4j.Logger log = logger();
        if (log.isErrorEnabled()) {
            log.error(ERROR_CODE_MESSAGE, statusCode, message);
        }
    }

    /**
     * <p>
     * This method is used to log error part.
     * </p>
     *
     * @param exception - trace of exception
     */
    public static void logError(Exception exception) {
        logger().error(exception.getMessage(), exception);
    }

    /**
     * <p>
     * This method is used to log error part with message.
     * </p>
     *
     * @param message   - content of log
     * @param exception - trace of exception
     */
    public static void logError(String message, Exception exception) {
        logger().error(message, exception);
    }

    /**
     * <p>
     * This method is used to log info part.
     * </p>
     *
     * @param message - content of log
     * @param aClass  - class entity
     */
    public static void logInfo(String message, Class<?> aClass) {
        org.slf4j.Logger log = logger();
        if (log.isInfoEnabled()) {
            log.info(MESSAGE_CLASS, message, aClass.getSimpleName());
        }
    }

    /**
     * <p>
     * This method is used to log info part.
     * </p>
     *
     * @param message - content of log
     */
    public static void logInfo(String message) {
        logger().info(message);
    }

    /**
     * <p>
     * This method is used to log warning part.
     * </p>
     *
     * @param message - content of log
     */
    public static void logWarn(String message) {
        logger().warn(message);
    }

    /**
     * <p>
     * This method is used to log trace part.
     * </p>
     *
     * @param message - content of log
     */
    public static void logTrace(String message) {
        logger().trace(message);
    }

}

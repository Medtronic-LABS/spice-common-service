package com.mdtlabs.coreplatform.commonservice.common.logger;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * <p>
 * Logger information
 * </p>
 *
 * @author Karthick Murugesan created on Jan 11, 2024
 *
 */
public abstract class BaseLogger {

    private static final StackWalker WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    private static final ClassValue<Logger> LOGGERS = new ClassValue<>() {
        @Override
        protected Logger computeValue(Class<?> type) {
            return LoggerFactory.getLogger(type);
        }
    };

    /**
     * <p>
     * The `protected BaseLogger() {}` is a constructor for the `BaseLogger` class.
     * </p>
     */
    protected BaseLogger() {}

    /**
     * <p>
     * Returns the SLF4J logger of the class that called the wrapper (the first stack frame outside
     * BaseLogger and its subclasses), cached per class. Logs used to go to one logger named
     * "Logger", so per-package levels could not be set (UHIS-3151).
     * ponytail: one stack walk per call (about a microsecond); move hot paths to @Slf4j if that ever shows up.
     * </p>
     *
     * @return the caller's logger
     */
    protected static Logger logger() {
        Class<?> caller = WALKER.walk(frames -> frames.map(StackWalker.StackFrame::getDeclaringClass)
                .filter(type -> !BaseLogger.class.isAssignableFrom(type))
                .findFirst()
                .orElse(BaseLogger.class));
        return LOGGERS.get(caller);
    }
}

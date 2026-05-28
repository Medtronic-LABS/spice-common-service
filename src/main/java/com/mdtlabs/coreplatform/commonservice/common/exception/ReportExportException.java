package com.mdtlabs.coreplatform.commonservice.common.exception;

/**
 * Thrown when report export generation fails.
 */
public class ReportExportException extends RuntimeException {

    public ReportExportException(String message, Throwable cause) {
        super(message, cause);
    }
}

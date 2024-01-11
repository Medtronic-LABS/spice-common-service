package com.mdtlabs.coreplatform.commonservice.common.exception;

import lombok.Builder;

import java.util.Objects;

/**
 * This class is used to handle error message.
 * 
 * @author Vigneshkumar Created on 30 Jun 2022
 */
@Builder
public class ErrorMessage {

	private final long dateTime;
	private final Boolean status;
	private final Integer errorCode;
	private final String message;
	private final String exception;

	public ErrorMessage(final long dateTime, final Boolean status, final Integer errorCode, final String message,
			final String exception) {
		this.dateTime = dateTime;
		this.status = status;
		this.errorCode = errorCode;
		this.message = message;
		this.exception = exception;
	}

	public Boolean getStatus() {
		return status;
	}

	public Integer getErrorCode() {
		return errorCode;
	}

	public String getMessage() {
		return message;
	}

	public String getException() {
		return exception;
	}

	public long getDateTime() {
		return dateTime;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return Boolean.TRUE;
		}
		if (o instanceof final ErrorMessage error) {
			return Objects.equals(getStatus(), error.getStatus()) && getErrorCode().equals(error.getErrorCode())
					&& Objects.equals(getMessage(), error.getMessage()) && Objects.equals(getException(), error.getException());
		}

		return Boolean.FALSE;
	}


	@Override
	public int hashCode() {
		return Objects.hash(getDateTime(), getStatus(), getErrorCode(), getMessage(), getException());
	}

	@Override
	public String toString() {
		return String.valueOf(getStatus());
	}

}

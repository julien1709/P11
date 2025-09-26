package com.ci.medhead.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AppException extends RuntimeException {

	protected HttpStatus status;
	protected String errorCode;

	public AppException(String message, HttpStatus status, String errorCode, Object... messageParams) {
		super(messageParams != null && messageParams.length > 0 ? String.format(message, messageParams) : message);
		this.status = status;
		this.errorCode = errorCode;
	}

	public AppException(Throwable cause, String message, HttpStatus status, String errorCode, Object... messageParams) {
		super(messageParams != null && messageParams.length > 0 ? String.format(message, messageParams) : message, cause);
		this.status = status;
		this.errorCode = errorCode;
	}

}

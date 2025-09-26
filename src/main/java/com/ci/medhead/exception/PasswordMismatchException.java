package com.ci.medhead.exception;

import org.springframework.http.HttpStatus;

public class PasswordMismatchException extends AppException {

	/**
	 * Constructeur
	 *
	 * @param message : le message d'erreur
	 */
	public PasswordMismatchException(String message, Object... params) {
		super(message, HttpStatus.UNAUTHORIZED, "password_mismatch_exception", params);
	}
}

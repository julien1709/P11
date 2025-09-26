package com.ci.medhead.exception;

import org.springframework.http.HttpStatus;

public class UserNotFoundException extends AppException {

	/**
	 * Constructeur
	 *
	 * @param message : le message d'erreur
	 */
	public UserNotFoundException(String message, Object... params) {
		super(message, HttpStatus.UNAUTHORIZED, "user_not_found_exception", params);
	}
}

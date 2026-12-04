package com.amantechnologies.cyberescap.exception;

import org.springframework.http.HttpStatus;

public class GameRuleException extends RuntimeException {

	private final HttpStatus status;

	public GameRuleException(HttpStatus status, String message) {
		super(message);
		this.status = status;
	}

	public HttpStatus getStatus() {
		return status;
	}
}

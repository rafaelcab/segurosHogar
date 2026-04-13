package com.segurohogar.backend.service.exception;

import java.util.Map;

public class ValidationException extends RuntimeException {

	private final Map<String, String> fieldErrors;

	public ValidationException(String message, Map<String, String> fieldErrors) {
		super(message);
		this.fieldErrors = Map.copyOf(fieldErrors);
	}

	public Map<String, String> getFieldErrors() {
		return fieldErrors;
	}
}

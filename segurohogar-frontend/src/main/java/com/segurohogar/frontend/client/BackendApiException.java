package com.segurohogar.frontend.client;

import org.springframework.http.HttpStatusCode;

import java.util.Map;

public class BackendApiException extends RuntimeException {

	private final HttpStatusCode statusCode;
	private final Map<String, String> fieldErrors;

	public BackendApiException(HttpStatusCode statusCode, String message, Map<String, String> fieldErrors) {
		super(message);
		this.statusCode = statusCode;
		this.fieldErrors = Map.copyOf(fieldErrors);
	}

	public HttpStatusCode getStatusCode() {
		return statusCode;
	}

	public Map<String, String> getFieldErrors() {
		return fieldErrors;
	}
}

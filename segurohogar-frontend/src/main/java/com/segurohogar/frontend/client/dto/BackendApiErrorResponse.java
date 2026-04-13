package com.segurohogar.frontend.client.dto;

import java.util.Map;

public record BackendApiErrorResponse(String message, Map<String, String> fieldErrors) {
}

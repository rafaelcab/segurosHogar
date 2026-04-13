package com.segurohogar.backend.controller.dto;

import java.util.Map;

public record ApiErrorResponse(String message, Map<String, String> fieldErrors) {
}

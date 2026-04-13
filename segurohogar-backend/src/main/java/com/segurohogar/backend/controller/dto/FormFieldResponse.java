package com.segurohogar.backend.controller.dto;

import java.util.List;

public record FormFieldResponse(
	String code,
	String label,
	String inputType,
	boolean required,
	String placeholder,
	String helpText,
	List<FieldOptionResponse> options
) {
}

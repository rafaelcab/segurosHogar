package com.segurohogar.frontend.client.dto;

import java.util.List;

public record FormFieldDto(
	String code,
	String label,
	String inputType,
	boolean required,
	String placeholder,
	String helpText,
	List<FieldOptionDto> options
) {
}

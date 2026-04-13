package com.segurohogar.backend.models;

import java.util.List;

public record FormFieldDefinition(
	String code,
	String label,
	FieldInputType inputType,
	boolean required,
	String placeholder,
	String helpText,
	List<FieldOption> options
) {
}

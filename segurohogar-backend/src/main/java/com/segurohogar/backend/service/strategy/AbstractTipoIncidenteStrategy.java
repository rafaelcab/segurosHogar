package com.segurohogar.backend.service.strategy;

import com.segurohogar.backend.models.FieldInputType;
import com.segurohogar.backend.models.FieldOption;
import com.segurohogar.backend.models.FormFieldDefinition;
import com.segurohogar.backend.models.GravedadIncidente;
import com.segurohogar.backend.models.NivelUrgenciaIncidente;
import com.segurohogar.backend.models.PhotoRequirement;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public abstract class AbstractTipoIncidenteStrategy implements TipoIncidenteStrategy {

	@Override
	public String resolveUbicacionEnPropiedad(Map<String, String> answers, String elementoDanado) {
		return firstNonBlank(elementoDanado, "No informada");
	}

	@Override
	public abstract GravedadIncidente resolveGravedadEstimada(Map<String, String> answers);

	@Override
	public abstract NivelUrgenciaIncidente resolveNivelUrgencia(Map<String, String> answers);

	@Override
	public void validateSpecificAnswers(Map<String, String> answers, Map<String, String> errors) {
		Map<String, String> safeAnswers = answers == null ? Map.of() : answers;
		List<FormFieldDefinition> fields = getSpecificFields();
		Set<String> allowedCodes = fields.stream().map(FormFieldDefinition::code).collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));

		for (String code : safeAnswers.keySet()) {
			if (!allowedCodes.contains(code)) {
				errors.put(code, "El campo especifico no corresponde al tipo indicado.");
			}
		}

		for (FormFieldDefinition field : fields) {
			String value = safeAnswers.get(field.code());
			if (field.required() && !StringUtils.hasText(value)) {
				errors.put(field.code(), "Este campo es obligatorio.");
				continue;
			}

			if (!StringUtils.hasText(value)) {
				continue;
			}

			validateValue(field, value.trim(), errors);
		}
	}

	protected FormFieldDefinition text(String code, String label, boolean required, String placeholder, String helpText) {
		return new FormFieldDefinition(code, label, FieldInputType.TEXT, required, placeholder, helpText, List.of());
	}

	protected FormFieldDefinition textarea(String code, String label, boolean required, String placeholder, String helpText) {
		return new FormFieldDefinition(code, label, FieldInputType.TEXTAREA, required, placeholder, helpText, List.of());
	}

	protected FormFieldDefinition number(String code, String label, boolean required, String placeholder, String helpText) {
		return new FormFieldDefinition(code, label, FieldInputType.NUMBER, required, placeholder, helpText, List.of());
	}

	protected FormFieldDefinition select(String code, String label, boolean required, String placeholder, String helpText, List<FieldOption> options) {
		return new FormFieldDefinition(code, label, FieldInputType.SELECT, required, placeholder, helpText, options);
	}

	protected FormFieldDefinition bool(String code, String label, boolean required, String helpText) {
		return new FormFieldDefinition(code, label, FieldInputType.BOOLEAN, required, null, helpText, List.of());
	}

	protected FieldOption option(String value, String label) {
		return new FieldOption(value, label);
	}

	protected PhotoRequirement photo(String code, String title, String subtitle, String description, String icon) {
		return new PhotoRequirement(code, title, subtitle, description, icon);
	}

	protected String answer(Map<String, String> answers, String code) {
		if (answers == null || !StringUtils.hasText(code)) {
			return null;
		}
		String value = answers.get(code);
		return StringUtils.hasText(value) ? value.trim() : null;
	}

	protected boolean isTrue(Map<String, String> answers, String code) {
		return "true".equalsIgnoreCase(answer(answers, code));
	}

	protected boolean isFalse(Map<String, String> answers, String code) {
		return "false".equalsIgnoreCase(answer(answers, code));
	}

	protected boolean answerEquals(Map<String, String> answers, String code, String expectedValue) {
		String value = answer(answers, code);
		return value != null && value.equalsIgnoreCase(expectedValue);
	}

	protected int intAnswer(Map<String, String> answers, String code) {
		String value = answer(answers, code);
		if (!StringUtils.hasText(value)) {
			return 0;
		}
		try {
			return Integer.parseInt(value);
		} catch (NumberFormatException ex) {
			return 0;
		}
	}

	protected String firstNonBlank(String... values) {
		for (String value : values) {
			if (StringUtils.hasText(value)) {
				return value.trim();
			}
		}
		return null;
	}

	private void validateValue(FormFieldDefinition field, String value, Map<String, String> errors) {
		switch (field.inputType()) {
			case SELECT -> validateSelect(field, value, errors);
			case BOOLEAN -> validateBoolean(field, value, errors);
			case NUMBER -> validateNumber(field, value, errors);
			default -> {
			}
		}
	}

	private void validateSelect(FormFieldDefinition field, String value, Map<String, String> errors) {
		boolean valid = field.options().stream().map(FieldOption::value).anyMatch(option -> option.equals(value));
		if (!valid) {
			errors.put(field.code(), "Seleccion no valida.");
		}
	}

	private void validateBoolean(FormFieldDefinition field, String value, Map<String, String> errors) {
		if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
			errors.put(field.code(), "Debe indicar si o no.");
		}
	}

	private void validateNumber(FormFieldDefinition field, String value, Map<String, String> errors) {
		try {
			BigDecimal number = new BigDecimal(value);
			if (number.compareTo(BigDecimal.ZERO) < 0) {
				errors.put(field.code(), "El valor numerico no puede ser negativo.");
			}
		} catch (NumberFormatException ex) {
			errors.put(field.code(), "Debe indicar un valor numerico valido.");
		}
	}
}

package com.segurohogar.frontend.client.dto;

import java.util.List;

public record FormularioDefinicionDto(
	List<FormFieldDto> commonFields,
	List<FormFieldDto> specificFields,
	List<PhotoRequirementDto> photoRequirements
) {
}

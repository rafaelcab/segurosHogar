package com.segurohogar.backend.controller.dto;

import java.util.List;

public record FormularioDefinicionResponse(
	List<FormFieldResponse> commonFields,
	List<FormFieldResponse> specificFields,
	List<PhotoRequirementResponse> photoRequirements
) {
}

package com.segurohogar.backend.facade;

import com.segurohogar.backend.controller.dto.FieldOptionResponse;
import com.segurohogar.backend.controller.dto.FormFieldResponse;
import com.segurohogar.backend.controller.dto.FormularioDefinicionResponse;
import com.segurohogar.backend.controller.dto.FormularioTipoResponse;
import com.segurohogar.backend.controller.dto.PhotoRequirementResponse;
import com.segurohogar.backend.models.FieldOption;
import com.segurohogar.backend.models.FormFieldDefinition;
import com.segurohogar.backend.models.PhotoRequirement;
import com.segurohogar.backend.models.TipoIncidente;
import com.segurohogar.backend.service.FormularioCatalogService;
import com.segurohogar.backend.service.strategy.TipoIncidenteStrategy;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FormularioFacade {

	private final FormularioCatalogService formularioCatalogService;

	public FormularioFacade(FormularioCatalogService formularioCatalogService) {
		this.formularioCatalogService = formularioCatalogService;
	}

	public List<FormularioTipoResponse> listarTipos() {
		return formularioCatalogService.getTiposIncidente().stream()
			.map(this::mapTipo)
			.toList();
	}

	public FormularioDefinicionResponse obtenerDefinicion(String tipoCode) {
		TipoIncidente tipoIncidente = formularioCatalogService.resolveTipo(tipoCode);
		TipoIncidenteStrategy strategy = formularioCatalogService.getStrategy(tipoIncidente);
		return new FormularioDefinicionResponse(
			formularioCatalogService.getCommonFields().stream().map(this::mapField).toList(),
			strategy.getSpecificFields().stream().map(this::mapField).toList(),
			strategy.getPhotoRequirements().stream().map(this::mapPhoto).toList()
		);
	}

	private FormularioTipoResponse mapTipo(TipoIncidente tipoIncidente) {
		return new FormularioTipoResponse(
			tipoIncidente.name(),
			tipoIncidente.getTitulo(),
			tipoIncidente.getDescripcion(),
			tipoIncidente.getIcono()
		);
	}

	private FormFieldResponse mapField(FormFieldDefinition definition) {
		return new FormFieldResponse(
			definition.code(),
			definition.label(),
			definition.inputType().name(),
			definition.required(),
			definition.placeholder(),
			definition.helpText(),
			definition.options().stream().map(this::mapOption).toList()
		);
	}

	private FieldOptionResponse mapOption(FieldOption option) {
		return new FieldOptionResponse(option.value(), option.label());
	}

	private PhotoRequirementResponse mapPhoto(PhotoRequirement requirement) {
		return new PhotoRequirementResponse(
			requirement.code(),
			requirement.title(),
			requirement.subtitle(),
			requirement.description(),
			requirement.icon()
		);
	}
}

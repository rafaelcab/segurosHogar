package com.segurohogar.backend.service;

import com.segurohogar.backend.models.FieldInputType;
import com.segurohogar.backend.models.FormFieldDefinition;
import com.segurohogar.backend.models.TipoIncidente;
import com.segurohogar.backend.service.exception.ValidationException;
import com.segurohogar.backend.service.strategy.TipoIncidenteStrategy;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class FormularioCatalogService {

	private final Map<TipoIncidente, TipoIncidenteStrategy> strategies;

	public FormularioCatalogService(List<TipoIncidenteStrategy> strategyList) {
		EnumMap<TipoIncidente, TipoIncidenteStrategy> map = new EnumMap<>(TipoIncidente.class);
		for (TipoIncidenteStrategy strategy : strategyList) {
			map.put(strategy.getTipo(), strategy);
		}
		this.strategies = Map.copyOf(map);
	}

	public List<TipoIncidente> getTiposIncidente() {
		return List.of(TipoIncidente.values());
	}

	public List<FormFieldDefinition> getCommonFields() {
		return List.of(
			new FormFieldDefinition("fechaSuceso", "Fecha del suceso", FieldInputType.DATE, true, null, null, List.of()),
			new FormFieldDefinition("horaSuceso", "Hora aproximada", FieldInputType.TIME, true, null, null, List.of()),
			new FormFieldDefinition("direccion", "Direccion completa", FieldInputType.TEXT, true, "Calle, numero, piso, puerta...", null, List.of()),
			new FormFieldDefinition("descripcion", "Descripcion del incidente", FieldInputType.TEXTAREA, true, "Describe lo ocurrido y los danos visibles", null, List.of()),
			new FormFieldDefinition("elementoDanado", "Elemento danado", FieldInputType.TEXT, true, "Ej: ventana del salon", null, List.of()),
			new FormFieldDefinition("nombreContacto", "Nombre de contacto", FieldInputType.TEXT, true, "Ej: Juan Perez", null, List.of()),
			new FormFieldDefinition("telefonoContacto", "Telefono de contacto", FieldInputType.TEXT, true, "Ej: +34 600 000 000", null, List.of()),
			new FormFieldDefinition("observaciones", "Observaciones", FieldInputType.TEXTAREA, false, "Informacion adicional opcional", null, List.of())
		);
	}

	public TipoIncidente resolveTipo(String tipoCode) {
		try {
			return TipoIncidente.fromCode(tipoCode);
		} catch (IllegalArgumentException ex) {
			throw new ValidationException(ex.getMessage(), Map.of("tipoIncidente", ex.getMessage()));
		}
	}

	public TipoIncidenteStrategy getStrategy(TipoIncidente tipoIncidente) {
		TipoIncidenteStrategy strategy = strategies.get(tipoIncidente);
		if (strategy == null) {
			throw new ValidationException("No existe definicion para el tipo de incidente indicado.", Map.of("tipoIncidente", "Tipo de incidente no soportado."));
		}
		return strategy;
	}
}

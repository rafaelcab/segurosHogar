package com.segurohogar.frontend.client.dto;

import java.util.List;
import java.util.Map;

public record ParteDetalleDto(
	Long id,
	String referencia,
	String tipoIncidente,
	String tituloTipo,
	String fechaSuceso,
	String horaSuceso,
	String direccion,
	String ubicacionEnPropiedad,
	String descripcion,
	String elementoDanado,
	String nombreContacto,
	String telefonoContacto,
	String observaciones,
	String estadoWizard,
	String estadoResolucion,
	CodeLabelDto gravedadEstimada,
	CodeLabelDto nivelUrgencia,
	CodeLabelDto estadoIncidente,
	List<TimelineStepDto> timelineSteps,
	Map<String, String> specificAnswers,
	List<EvidenciaResumenDto> evidencias
) {
}

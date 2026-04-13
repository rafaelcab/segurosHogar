package com.segurohogar.backend.controller.dto;

import com.segurohogar.backend.models.TipoIncidente;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public record ParteDetalleResponse(
	Long id,
	String referencia,
	TipoIncidente tipoIncidente,
	String tituloTipo,
	LocalDate fechaSuceso,
	LocalTime horaSuceso,
	String direccion,
	String ubicacionEnPropiedad,
	String descripcion,
	String elementoDanado,
	String nombreContacto,
	String telefonoContacto,
	String observaciones,
	String estadoWizard,
	String estadoResolucion,
	CodeLabelResponse gravedadEstimada,
	CodeLabelResponse nivelUrgencia,
	CodeLabelResponse estadoIncidente,
	List<TimelineStepResponse> timelineSteps,
	Map<String, String> specificAnswers,
	List<EvidenciaResumenResponse> evidencias
) {
}

package com.segurohogar.backend.controller.dto;

import com.segurohogar.backend.models.TipoIncidente;

import java.time.LocalDate;

public record ParteResumenResponse(
	Long id,
	String referencia,
	TipoIncidente tipoIncidente,
	String tituloTipo,
	String tituloParte,
	String iconoTipo,
	LocalDate fechaSuceso,
	String direccion,
	String estadoWizard,
	String estadoResolucion
) {
}

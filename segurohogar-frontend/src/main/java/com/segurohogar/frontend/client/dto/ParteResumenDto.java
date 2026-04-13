package com.segurohogar.frontend.client.dto;

public record ParteResumenDto(
	Long id,
	String referencia,
	String tipoIncidente,
	String tituloTipo,
	String tituloParte,
	String iconoTipo,
	String fechaSuceso,
	String direccion,
	String estadoWizard,
	String estadoResolucion
) {
}

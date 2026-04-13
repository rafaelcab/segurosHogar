package com.segurohogar.frontend.client.dto;

public record EvidenciaResumenDto(
	String codigoVista,
	String nombreOriginal,
	String contentType,
	long tamano
) {
}

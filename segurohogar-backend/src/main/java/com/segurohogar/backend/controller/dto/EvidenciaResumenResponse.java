package com.segurohogar.backend.controller.dto;

public record EvidenciaResumenResponse(
	String codigoVista,
	String nombreOriginal,
	String contentType,
	long tamano
) {
}

package com.segurohogar.frontend.client.dto;

import java.util.Map;

public record GuardarParteRequestDto(
	String tipoIncidente,
	String fechaSuceso,
	String horaSuceso,
	String direccion,
	String descripcion,
	String elementoDanado,
	String nombreContacto,
	String telefonoContacto,
	String observaciones,
	Map<String, String> specificAnswers
) {
}

package com.segurohogar.backend.service;

import com.segurohogar.backend.models.TipoIncidente;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

public record GuardarParteCommand(
	TipoIncidente tipoIncidente,
	LocalDate fechaSuceso,
	LocalTime horaSuceso,
	String direccion,
	String descripcion,
	String elementoDanado,
	String nombreContacto,
	String telefonoContacto,
	String observaciones,
	Map<String, String> specificAnswers
) {
}

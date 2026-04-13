package com.segurohogar.backend.models;

import java.util.Arrays;

public enum TipoIncidente {
	ROTURA_CRISTAL_VENTANA(
		"Rotura de cristal o ventana",
		"Ventanas, puertas o cristales danados.",
		"window"
	),
	AVERIA_BANO(
		"Averia en el bano",
		"Fugas, atascos o roturas en sanitarios.",
		"plumbing"
	),
	ROTURA_MAMPARA(
		"Rotura de mampara",
		"Danos en mamparas de ducha o bano.",
		"shower"
	),
	ROTURA_VITROCERAMICA(
		"Rotura de vitroceramica",
		"Grietas, golpes o averias en la placa.",
		"cooking"
	),
	INUNDACION_FUGA_AGUA(
		"Danos por inundacion o fuga de agua",
		"Entrada de agua o escapes en la vivienda.",
		"flood"
	),
	INCENDIO_HUMO_FUEGO(
		"Incendio o danos por humo o fuego",
		"Siniestros relacionados con fuego o humo.",
		"local_fire_department"
	);

	private final String titulo;
	private final String descripcion;
	private final String icono;

	TipoIncidente(String titulo, String descripcion, String icono) {
		this.titulo = titulo;
		this.descripcion = descripcion;
		this.icono = icono;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public String getIcono() {
		return icono;
	}

	public static TipoIncidente fromCode(String code) {
		if (code == null || code.isBlank()) {
			throw new IllegalArgumentException("El tipo de incidente es obligatorio.");
		}

		return Arrays.stream(values())
			.filter(value -> value.name().equalsIgnoreCase(code.trim()))
			.findFirst()
			.orElseThrow(() -> new IllegalArgumentException("El tipo de incidente indicado no existe."));
	}
}

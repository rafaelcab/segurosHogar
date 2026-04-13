package com.segurohogar.backend.models;

public enum EstadoResolucionParte {
	ENVIADO("Enviado"),
	EN_REVISION("En Revision"),
	PENDIENTE_VALIDACION("Pendiente de Validacion"),
	RESUELTO("Resuelto");

	private final String label;

	EstadoResolucionParte(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}

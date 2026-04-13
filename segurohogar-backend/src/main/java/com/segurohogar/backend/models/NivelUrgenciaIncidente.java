package com.segurohogar.backend.models;

public enum NivelUrgenciaIncidente {
	PLANIFICABLE("Planificable"),
	PRIORITARIA("Prioritaria"),
	INMEDIATA("Inmediata");

	private final String label;

	NivelUrgenciaIncidente(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}

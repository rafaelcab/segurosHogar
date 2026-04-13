package com.segurohogar.backend.models;

public enum GravedadIncidente {
	BAJA("Baja"),
	MEDIA("Media"),
	ALTA("Alta");

	private final String label;

	GravedadIncidente(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}

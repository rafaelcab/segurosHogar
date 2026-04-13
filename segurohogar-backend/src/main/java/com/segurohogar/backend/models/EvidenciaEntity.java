package com.segurohogar.backend.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "evidencias")
public class EvidenciaEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "parte_id", nullable = false)
	private ParteEntity parte;

	@Column(nullable = false, length = 100)
	private String codigoVista;

	@Column(nullable = false, length = 255)
	private String nombreOriginal;

	@Column(nullable = false, length = 100)
	private String contentType;

	@Lob
	@Column(nullable = false)
	private byte[] contenido;

	@Column(nullable = false)
	private long tamano;

	public Long getId() {
		return id;
	}

	public ParteEntity getParte() {
		return parte;
	}

	public void setParte(ParteEntity parte) {
		this.parte = parte;
	}

	public String getCodigoVista() {
		return codigoVista;
	}

	public void setCodigoVista(String codigoVista) {
		this.codigoVista = codigoVista;
	}

	public String getNombreOriginal() {
		return nombreOriginal;
	}

	public void setNombreOriginal(String nombreOriginal) {
		this.nombreOriginal = nombreOriginal;
	}

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public byte[] getContenido() {
		return contenido;
	}

	public void setContenido(byte[] contenido) {
		this.contenido = contenido;
	}

	public long getTamano() {
		return tamano;
	}

	public void setTamano(long tamano) {
		this.tamano = tamano;
	}
}

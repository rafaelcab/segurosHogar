package com.segurohogar.backend.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "respuestas_especificas")
public class RespuestaEspecificaEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "parte_id", nullable = false)
	private ParteEntity parte;

	@Column(nullable = false, length = 100)
	private String codigoCampo;

	@Column(nullable = false, length = 2000)
	private String valor;

	public Long getId() {
		return id;
	}

	public ParteEntity getParte() {
		return parte;
	}

	public void setParte(ParteEntity parte) {
		this.parte = parte;
	}

	public String getCodigoCampo() {
		return codigoCampo;
	}

	public void setCodigoCampo(String codigoCampo) {
		this.codigoCampo = codigoCampo;
	}

	public String getValor() {
		return valor;
	}

	public void setValor(String valor) {
		this.valor = valor;
	}
}

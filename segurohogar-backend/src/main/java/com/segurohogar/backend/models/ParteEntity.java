package com.segurohogar.backend.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "partes")
public class ParteEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 64)
	private TipoIncidente tipoIncidente;

	@Column(nullable = false)
	private LocalDate fechaSuceso;

	@Column(nullable = false)
	private LocalTime horaSuceso;

	@Column(nullable = false, length = 255)
	private String direccion;

	@Column(nullable = false, length = 2000)
	private String descripcion;

	@Column(nullable = false, length = 255)
	private String elementoDanado;

	@Column(nullable = false, length = 120)
	private String nombreContacto;

	@Column(nullable = false, length = 40)
	private String telefonoContacto;

	@Column(length = 2000)
	private String observaciones;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private EstadoWizard estadoWizard;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private EstadoResolucionParte estadoResolucion;

	@OneToMany(mappedBy = "parte", cascade = CascadeType.ALL, orphanRemoval = true)
	private Set<RespuestaEspecificaEntity> respuestasEspecificas = new LinkedHashSet<>();

	@OneToMany(mappedBy = "parte", cascade = CascadeType.ALL, orphanRemoval = true)
	private Set<EvidenciaEntity> evidencias = new LinkedHashSet<>();

	public Long getId() {
		return id;
	}

	public TipoIncidente getTipoIncidente() {
		return tipoIncidente;
	}

	public void setTipoIncidente(TipoIncidente tipoIncidente) {
		this.tipoIncidente = tipoIncidente;
	}

	public LocalDate getFechaSuceso() {
		return fechaSuceso;
	}

	public void setFechaSuceso(LocalDate fechaSuceso) {
		this.fechaSuceso = fechaSuceso;
	}

	public LocalTime getHoraSuceso() {
		return horaSuceso;
	}

	public void setHoraSuceso(LocalTime horaSuceso) {
		this.horaSuceso = horaSuceso;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public String getElementoDanado() {
		return elementoDanado;
	}

	public void setElementoDanado(String elementoDanado) {
		this.elementoDanado = elementoDanado;
	}

	public String getNombreContacto() {
		return nombreContacto;
	}

	public void setNombreContacto(String nombreContacto) {
		this.nombreContacto = nombreContacto;
	}

	public String getTelefonoContacto() {
		return telefonoContacto;
	}

	public void setTelefonoContacto(String telefonoContacto) {
		this.telefonoContacto = telefonoContacto;
	}

	public String getObservaciones() {
		return observaciones;
	}

	public void setObservaciones(String observaciones) {
		this.observaciones = observaciones;
	}

	public EstadoWizard getEstadoWizard() {
		return estadoWizard;
	}

	public void setEstadoWizard(EstadoWizard estadoWizard) {
		this.estadoWizard = estadoWizard;
	}

	public EstadoResolucionParte getEstadoResolucion() {
		return estadoResolucion;
	}

	public void setEstadoResolucion(EstadoResolucionParte estadoResolucion) {
		this.estadoResolucion = estadoResolucion;
	}

	public Set<RespuestaEspecificaEntity> getRespuestasEspecificas() {
		return respuestasEspecificas;
	}

	public void addRespuestaEspecifica(RespuestaEspecificaEntity respuesta) {
		respuestasEspecificas.add(respuesta);
		respuesta.setParte(this);
	}

	public void clearRespuestasEspecificas() {
		respuestasEspecificas.forEach(respuesta -> respuesta.setParte(null));
		respuestasEspecificas.clear();
	}

	public Set<EvidenciaEntity> getEvidencias() {
		return evidencias;
	}

	public void addEvidencia(EvidenciaEntity evidencia) {
		evidencias.add(evidencia);
		evidencia.setParte(this);
	}

	public void removeEvidencia(EvidenciaEntity evidencia) {
		evidencias.remove(evidencia);
		evidencia.setParte(null);
	}

	public void clearEvidencias() {
		evidencias.forEach(evidencia -> evidencia.setParte(null));
		evidencias.clear();
	}
}

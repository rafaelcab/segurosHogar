package com.segurohogar.backend.service.strategy;

import com.segurohogar.backend.models.FormFieldDefinition;
import com.segurohogar.backend.models.GravedadIncidente;
import com.segurohogar.backend.models.NivelUrgenciaIncidente;
import com.segurohogar.backend.models.PhotoRequirement;
import com.segurohogar.backend.models.TipoIncidente;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class IncendioHumoFuegoStrategy extends AbstractTipoIncidenteStrategy {

	@Override
	public TipoIncidente getTipo() {
		return TipoIncidente.INCENDIO_HUMO_FUEGO;
	}

	@Override
	public List<FormFieldDefinition> getSpecificFields() {
		return List.of(
			text("zonaOrigen", "Zona donde se origino", true, "Ej: cocina", null),
			text("elementoProvocoIncidente", "Elemento que provoco el incidente", true, "Ej: campana extractora", null),
			textarea("danosVisibles", "Danos visibles", true, "Resume las zonas y objetos con marcas de humo o fuego", null),
			bool("mobiliarioElectrodomesticosAfectados", "Hay mobiliario o electrodomesticos afectados", true, null),
			select("tipoIncendio", "Solo humo o tambien fuego", true, null, null, List.of(
				option("solo_humo", "Solo humo"),
				option("humo_y_fuego", "Humo y fuego")
			)),
			bool("intervinieronBomberos", "Han intervenido bomberos", true, null)
		);
	}

	@Override
	public List<PhotoRequirement> getPhotoRequirements() {
		return List.of(
			photo("vista_general_zona", "Vista general de la zona", "Plano amplio", "Muestra la estancia completa afectada por humo o fuego.", "zoom_out_map"),
			photo("origen_incidente", "Origen del incidente", "Foco inicial", "Enfoca el punto donde se inicio el siniestro.", "local_fire_department"),
			photo("danos_visibles_mobiliario", "Danos visibles en mobiliario", "Impacto material", "Fotografia muebles, electrodomesticos o paredes con danos visibles.", "inventory_2")
		);
	}

	@Override
	public String resolveUbicacionEnPropiedad(java.util.Map<String, String> answers, String elementoDanado) {
		return firstNonBlank(answer(answers, "zonaOrigen"), elementoDanado, "No informada");
	}

	@Override
	public GravedadIncidente resolveGravedadEstimada(java.util.Map<String, String> answers) {
		if (answerEquals(answers, "tipoIncendio", "humo_y_fuego") || isTrue(answers, "intervinieronBomberos")) {
			return GravedadIncidente.ALTA;
		}
		if (isTrue(answers, "mobiliarioElectrodomesticosAfectados")) {
			return GravedadIncidente.MEDIA;
		}
		return GravedadIncidente.BAJA;
	}

	@Override
	public NivelUrgenciaIncidente resolveNivelUrgencia(java.util.Map<String, String> answers) {
		if (answerEquals(answers, "tipoIncendio", "humo_y_fuego") || isTrue(answers, "intervinieronBomberos")) {
			return NivelUrgenciaIncidente.INMEDIATA;
		}
		if (isTrue(answers, "mobiliarioElectrodomesticosAfectados")) {
			return NivelUrgenciaIncidente.PRIORITARIA;
		}
		return NivelUrgenciaIncidente.PLANIFICABLE;
	}
}

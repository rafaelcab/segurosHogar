package com.segurohogar.backend.service.strategy;

import com.segurohogar.backend.models.FormFieldDefinition;
import com.segurohogar.backend.models.GravedadIncidente;
import com.segurohogar.backend.models.NivelUrgenciaIncidente;
import com.segurohogar.backend.models.PhotoRequirement;
import com.segurohogar.backend.models.TipoIncidente;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InundacionFugaAguaStrategy extends AbstractTipoIncidenteStrategy {

	@Override
	public TipoIncidente getTipo() {
		return TipoIncidente.INUNDACION_FUGA_AGUA;
	}

	@Override
	public List<FormFieldDefinition> getSpecificFields() {
		return List.of(
			select("origenAgua", "Origen del agua", true, null, null, List.of(
				option("red_general", "Tuberia de red general"),
				option("tuberia_privada", "Tuberia privada"),
				option("electrodomestico", "Electrodomestico"),
				option("griferia", "Griferia"),
				option("meteorologia", "Fenomeno meteorologico"),
				option("desconocido", "Desconocido")
			)),
			text("zonaAfectada", "Zona afectada", true, "Ej: salon y pasillo", null),
			text("tiempoEstimadoFuga", "Tiempo estimado con fuga", true, "Ej: 2 horas", null),
			textarea("elementosDanadosEspecificos", "Elementos danados", true, "Describe los objetos o superficies afectados", null),
			bool("sigueSaliendoAgua", "Sigue saliendo agua", true, null),
			bool("suministroCortado", "Se ha cortado el suministro", true, null)
		);
	}

	@Override
	public List<PhotoRequirement> getPhotoRequirements() {
		return List.of(
			photo("vista_general_estancia", "Vista general de la estancia", "Plano amplio", "Enfoca la habitacion completa para mostrar el alcance del agua.", "zoom_out_map"),
			photo("origen_agua", "Origen del agua", "Foco del incidente", "Fotografia la tuberia, grifo o punto por el que sale el agua.", "water_drop"),
			photo("objetos_zona_afectada", "Objetos o zona afectada", "Danos visibles", "Muestra suelos, muebles o enseres alcanzados por la fuga.", "inventory_2")
		);
	}

	@Override
	public String resolveUbicacionEnPropiedad(java.util.Map<String, String> answers, String elementoDanado) {
		return firstNonBlank(answer(answers, "zonaAfectada"), elementoDanado, "No informada");
	}

	@Override
	public GravedadIncidente resolveGravedadEstimada(java.util.Map<String, String> answers) {
		if (isTrue(answers, "sigueSaliendoAgua")) {
			return GravedadIncidente.ALTA;
		}
		if (isFalse(answers, "sigueSaliendoAgua") && isFalse(answers, "suministroCortado")) {
			return GravedadIncidente.MEDIA;
		}
		return GravedadIncidente.BAJA;
	}

	@Override
	public NivelUrgenciaIncidente resolveNivelUrgencia(java.util.Map<String, String> answers) {
		if (isTrue(answers, "sigueSaliendoAgua")) {
			return NivelUrgenciaIncidente.INMEDIATA;
		}
		if (isFalse(answers, "suministroCortado")) {
			return NivelUrgenciaIncidente.PRIORITARIA;
		}
		return NivelUrgenciaIncidente.PLANIFICABLE;
	}
}

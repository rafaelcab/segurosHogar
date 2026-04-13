package com.segurohogar.backend.service.strategy;

import com.segurohogar.backend.models.FormFieldDefinition;
import com.segurohogar.backend.models.GravedadIncidente;
import com.segurohogar.backend.models.NivelUrgenciaIncidente;
import com.segurohogar.backend.models.PhotoRequirement;
import com.segurohogar.backend.models.TipoIncidente;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AveriaBanoStrategy extends AbstractTipoIncidenteStrategy {

	@Override
	public TipoIncidente getTipo() {
		return TipoIncidente.AVERIA_BANO;
	}

	@Override
	public List<FormFieldDefinition> getSpecificFields() {
		return List.of(
			select("tipoSanitario", "Tipo de sanitario", true, null, null, List.of(
				option("wc", "WC"),
				option("lavabo", "Lavabo"),
				option("ducha", "Ducha"),
				option("banera", "Banera")
			)),
			select("tipoProblema", "Tipo de problema", true, null, null, List.of(
				option("fuga_agua", "Fuga de agua"),
				option("atasco", "Atasco"),
				option("rotura", "Rotura"),
				option("mal_funcionamiento", "Mal funcionamiento")
			)),
			bool("aguaSigueCorriendo", "El agua sigue corriendo", true, null),
			bool("sePuedeUsarSanitario", "Se puede usar el sanitario", true, null),
			select("nivelUrgencia", "Nivel de urgencia", true, null, null, List.of(
				option("bajo", "Bajo"),
				option("medio", "Medio"),
				option("alto", "Alto")
			)),
			text("zonaAfectada", "Zona afectada", true, "Ej: bano principal", null)
		);
	}

	@Override
	public List<PhotoRequirement> getPhotoRequirements() {
		return List.of(
			photo("vista_general_bano", "Vista general del bano", "Plano amplio", "Enfoca toda la estancia para entender el alcance de la incidencia.", "zoom_out_map"),
			photo("elemento_sanitario_afectado", "Sanitario afectado", "Elemento principal", "Haz una foto clara del WC, lavabo, ducha o banera afectados.", "plumbing"),
			photo("origen_fuga_atasco", "Origen de la fuga o atasco", "Detalle tecnico", "Muestra la salida de agua, atasco o zona exacta del fallo.", "water_drop")
		);
	}

	@Override
	public String resolveUbicacionEnPropiedad(java.util.Map<String, String> answers, String elementoDanado) {
		return firstNonBlank(answer(answers, "zonaAfectada"), elementoDanado, "No informada");
	}

	@Override
	public GravedadIncidente resolveGravedadEstimada(java.util.Map<String, String> answers) {
		if (isTrue(answers, "aguaSigueCorriendo") || isFalse(answers, "sePuedeUsarSanitario") || answerEquals(answers, "nivelUrgencia", "alto")) {
			return GravedadIncidente.ALTA;
		}
		if (answerEquals(answers, "nivelUrgencia", "medio")) {
			return GravedadIncidente.MEDIA;
		}
		return GravedadIncidente.BAJA;
	}

	@Override
	public NivelUrgenciaIncidente resolveNivelUrgencia(java.util.Map<String, String> answers) {
		if (isTrue(answers, "aguaSigueCorriendo") || answerEquals(answers, "nivelUrgencia", "alto")) {
			return NivelUrgenciaIncidente.INMEDIATA;
		}
		if (answerEquals(answers, "nivelUrgencia", "medio")) {
			return NivelUrgenciaIncidente.PRIORITARIA;
		}
		return NivelUrgenciaIncidente.PLANIFICABLE;
	}
}

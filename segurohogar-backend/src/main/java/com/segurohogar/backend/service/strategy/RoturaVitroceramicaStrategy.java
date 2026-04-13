package com.segurohogar.backend.service.strategy;

import com.segurohogar.backend.models.FormFieldDefinition;
import com.segurohogar.backend.models.GravedadIncidente;
import com.segurohogar.backend.models.NivelUrgenciaIncidente;
import com.segurohogar.backend.models.PhotoRequirement;
import com.segurohogar.backend.models.TipoIncidente;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RoturaVitroceramicaStrategy extends AbstractTipoIncidenteStrategy {

	@Override
	public TipoIncidente getTipo() {
		return TipoIncidente.ROTURA_VITROCERAMICA;
	}

	@Override
	public List<FormFieldDefinition> getSpecificFields() {
		return List.of(
			text("marcaModelo", "Marca o modelo", true, "Ej: Bosch Serie 4", null),
			number("fuegosAfectados", "Numero de fuegos afectados", true, "0", null),
			select("tipoDano", "Tipo de dano", true, null, null, List.of(
				option("grieta", "Grieta"),
				option("rotura", "Rotura"),
				option("no_funciona", "No funciona")
			)),
			bool("funcionaParcialmente", "Funciona parcialmente", true, null),
			select("producidoPor", "Se produjo por golpe o por uso", true, null, null, List.of(
				option("golpe", "Golpe"),
				option("uso", "Uso"),
				option("desconocido", "Desconocido")
			))
		);
	}

	@Override
	public List<PhotoRequirement> getPhotoRequirements() {
		return List.of(
			photo("vista_general_cocina", "Vista general de la cocina", "Plano amplio", "Incluye la placa en su contexto para entender la instalacion.", "zoom_out_map"),
			photo("detalle_grieta_rotura", "Detalle de la grieta o rotura", "Plano cercano", "Acerca la imagen a la zona dañada de la vitroceramica.", "center_focus_strong"),
			photo("etiqueta_marca_modelo", "Etiqueta de marca y modelo", "Identificacion", "Fotografia la pegatina o referencia tecnica del aparato.", "sell")
		);
	}

	@Override
	public String resolveUbicacionEnPropiedad(java.util.Map<String, String> answers, String elementoDanado) {
		return "Cocina";
	}

	@Override
	public GravedadIncidente resolveGravedadEstimada(java.util.Map<String, String> answers) {
		int fuegosAfectados = intAnswer(answers, "fuegosAfectados");
		if (answerEquals(answers, "tipoDano", "rotura") || fuegosAfectados >= 2 || isFalse(answers, "funcionaParcialmente")) {
			return GravedadIncidente.ALTA;
		}
		if (answerEquals(answers, "tipoDano", "grieta") || answerEquals(answers, "tipoDano", "no_funciona")) {
			return GravedadIncidente.MEDIA;
		}
		return GravedadIncidente.BAJA;
	}

	@Override
	public NivelUrgenciaIncidente resolveNivelUrgencia(java.util.Map<String, String> answers) {
		int fuegosAfectados = intAnswer(answers, "fuegosAfectados");
		if (answerEquals(answers, "tipoDano", "rotura") && isFalse(answers, "funcionaParcialmente")) {
			return NivelUrgenciaIncidente.INMEDIATA;
		}
		if (fuegosAfectados >= 2 || answerEquals(answers, "tipoDano", "no_funciona")) {
			return NivelUrgenciaIncidente.PRIORITARIA;
		}
		return NivelUrgenciaIncidente.PLANIFICABLE;
	}
}

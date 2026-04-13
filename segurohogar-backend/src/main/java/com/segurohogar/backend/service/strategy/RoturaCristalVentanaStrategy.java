package com.segurohogar.backend.service.strategy;

import com.segurohogar.backend.models.FormFieldDefinition;
import com.segurohogar.backend.models.GravedadIncidente;
import com.segurohogar.backend.models.NivelUrgenciaIncidente;
import com.segurohogar.backend.models.PhotoRequirement;
import com.segurohogar.backend.models.TipoIncidente;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RoturaCristalVentanaStrategy extends AbstractTipoIncidenteStrategy {

	@Override
	public TipoIncidente getTipo() {
		return TipoIncidente.ROTURA_CRISTAL_VENTANA;
	}

	@Override
	public List<FormFieldDefinition> getSpecificFields() {
		return List.of(
			select("tipoCristal", "Tipo de cristal", true, null, null, List.of(
				option("simple", "Simple"),
				option("doble", "Doble"),
				option("templado", "Templado"),
				option("laminado", "Laminado"),
				option("otro", "Otro")
			)),
			select("ubicacion", "Ubicacion", true, null, null, List.of(
				option("ventana", "Ventana"),
				option("puerta", "Puerta"),
				option("balcon", "Balcon"),
				option("espejo", "Espejo"),
				option("otro", "Otro")
			)),
			text("tamanoAproximado", "Tamano aproximado", true, "Ej: 120x80 cm", null),
			bool("totalmenteRoto", "Esta totalmente roto o agrietado", true, null),
			bool("riesgoCaidaOCortes", "Hay riesgo de caida o cortes", true, null)
		);
	}

	@Override
	public List<PhotoRequirement> getPhotoRequirements() {
		return List.of(
			photo("vista_general_estancia", "Vista general de la estancia", "Plano amplio", "Muestra la habitacion y la zona donde esta el cristal o ventana afectada.", "zoom_out_map"),
			photo("detalle_rotura", "Detalle de la rotura", "Plano cercano", "Acerca la imagen al cristal roto para que se vea la grieta o la fragmentacion.", "center_focus_strong"),
			photo("riesgo_bordes_o_caida", "Riesgo de bordes o caida", "Seguridad", "Fotografia los bordes cortantes o la zona con riesgo de desprendimiento.", "warning")
		);
	}

	@Override
	public String resolveUbicacionEnPropiedad(java.util.Map<String, String> answers, String elementoDanado) {
		return firstNonBlank(answer(answers, "ubicacion"), elementoDanado, "No informada");
	}

	@Override
	public GravedadIncidente resolveGravedadEstimada(java.util.Map<String, String> answers) {
		if (isTrue(answers, "riesgoCaidaOCortes")) {
			return GravedadIncidente.ALTA;
		}
		if (isTrue(answers, "totalmenteRoto")) {
			return GravedadIncidente.MEDIA;
		}
		return GravedadIncidente.BAJA;
	}

	@Override
	public NivelUrgenciaIncidente resolveNivelUrgencia(java.util.Map<String, String> answers) {
		if (isTrue(answers, "riesgoCaidaOCortes")) {
			return NivelUrgenciaIncidente.INMEDIATA;
		}
		if (isTrue(answers, "totalmenteRoto")) {
			return NivelUrgenciaIncidente.PRIORITARIA;
		}
		return NivelUrgenciaIncidente.PLANIFICABLE;
	}
}

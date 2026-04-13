package com.segurohogar.backend.service.strategy;

import com.segurohogar.backend.models.FormFieldDefinition;
import com.segurohogar.backend.models.GravedadIncidente;
import com.segurohogar.backend.models.NivelUrgenciaIncidente;
import com.segurohogar.backend.models.PhotoRequirement;
import com.segurohogar.backend.models.TipoIncidente;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RoturaMamparaStrategy extends AbstractTipoIncidenteStrategy {

	@Override
	public TipoIncidente getTipo() {
		return TipoIncidente.ROTURA_MAMPARA;
	}

	@Override
	public List<FormFieldDefinition> getSpecificFields() {
		return List.of(
			select("tipoMampara", "Tipo de mampara", true, null, null, List.of(
				option("corredera", "Corredera"),
				option("abatible", "Abatible"),
				option("fija", "Fija")
			)),
			text("material", "Material", true, "Ej: cristal templado", null),
			bool("puertaSigueFuncionando", "La puerta sigue funcionando", true, null),
			bool("cristalTempladoFragmentado", "Cristal templado fragmentado", true, null),
			bool("impideUsarDuchaOBano", "Impide usar ducha o bano", true, null)
		);
	}

	@Override
	public List<PhotoRequirement> getPhotoRequirements() {
		return List.of(
			photo("vista_general_ducha", "Vista general de la ducha", "Plano amplio", "Incluye la mampara completa para ver su estado general.", "zoom_out_map"),
			photo("detalle_rotura_cristal", "Detalle de la rotura", "Plano cercano", "Muestra el cristal roto, los fragmentos o la grieta principal.", "center_focus_strong"),
			photo("guia_puerta_herrajes", "Guias o herrajes", "Funcionamiento", "Fotografia las guias, bisagras o ruedas si tambien estan afectadas.", "hardware")
		);
	}

	@Override
	public String resolveUbicacionEnPropiedad(java.util.Map<String, String> answers, String elementoDanado) {
		return "Zona de ducha o bano";
	}

	@Override
	public GravedadIncidente resolveGravedadEstimada(java.util.Map<String, String> answers) {
		if (isTrue(answers, "impideUsarDuchaOBano") || isTrue(answers, "cristalTempladoFragmentado")) {
			return GravedadIncidente.ALTA;
		}
		if (isFalse(answers, "puertaSigueFuncionando")) {
			return GravedadIncidente.MEDIA;
		}
		return GravedadIncidente.BAJA;
	}

	@Override
	public NivelUrgenciaIncidente resolveNivelUrgencia(java.util.Map<String, String> answers) {
		if (isTrue(answers, "cristalTempladoFragmentado")) {
			return NivelUrgenciaIncidente.INMEDIATA;
		}
		if (isTrue(answers, "impideUsarDuchaOBano") || isFalse(answers, "puertaSigueFuncionando")) {
			return NivelUrgenciaIncidente.PRIORITARIA;
		}
		return NivelUrgenciaIncidente.PLANIFICABLE;
	}
}

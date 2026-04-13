package com.segurohogar.backend.service;

import com.segurohogar.backend.models.EstadoResolucionParte;
import com.segurohogar.backend.models.GravedadIncidente;
import com.segurohogar.backend.models.NivelUrgenciaIncidente;
import com.segurohogar.backend.models.ParteEntity;
import com.segurohogar.backend.models.RespuestaEspecificaEntity;
import com.segurohogar.backend.service.strategy.TipoIncidenteStrategy;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DetalleIncidenteService {

	private static final List<EstadoResolucionParte> TIMELINE_ORDER = List.of(
		EstadoResolucionParte.ENVIADO,
		EstadoResolucionParte.PENDIENTE_VALIDACION,
		EstadoResolucionParte.EN_REVISION,
		EstadoResolucionParte.RESUELTO
	);

	private final FormularioCatalogService formularioCatalogService;

	public DetalleIncidenteService(FormularioCatalogService formularioCatalogService) {
		this.formularioCatalogService = formularioCatalogService;
	}

	public DetalleIncidenteData buildDetalle(ParteEntity parte) {
		Map<String, String> answers = buildAnswers(parte);
		TipoIncidenteStrategy strategy = formularioCatalogService.getStrategy(parte.getTipoIncidente());
		EstadoResolucionParte estadoIncidente = parte.getEstadoResolucion();

		return new DetalleIncidenteData(
			strategy.resolveUbicacionEnPropiedad(answers, parte.getElementoDanado()),
			strategy.resolveGravedadEstimada(answers),
			strategy.resolveNivelUrgencia(answers),
			estadoIncidente,
			buildTimeline(estadoIncidente)
		);
	}

	private Map<String, String> buildAnswers(ParteEntity parte) {
		Map<String, String> answers = new LinkedHashMap<>();
		for (RespuestaEspecificaEntity respuesta : parte.getRespuestasEspecificas()) {
			answers.put(respuesta.getCodigoCampo(), respuesta.getValor());
		}
		return answers;
	}

	private List<TimelineStepData> buildTimeline(EstadoResolucionParte currentState) {
		int currentIndex = TIMELINE_ORDER.indexOf(currentState);
		return TIMELINE_ORDER.stream()
			.map(step -> new TimelineStepData(step, resolveVisualState(TIMELINE_ORDER.indexOf(step), currentIndex)))
			.toList();
	}

	private String resolveVisualState(int stepIndex, int currentIndex) {
		if (stepIndex < currentIndex) {
			return "done";
		}
		if (stepIndex == currentIndex) {
			return "active";
		}
		return "pending";
	}

	public record DetalleIncidenteData(
		String ubicacionEnPropiedad,
		GravedadIncidente gravedadEstimada,
		NivelUrgenciaIncidente nivelUrgencia,
		EstadoResolucionParte estadoIncidente,
		List<TimelineStepData> timelineSteps
	) {
	}

	public record TimelineStepData(
		EstadoResolucionParte estado,
		String visualState
	) {
	}
}

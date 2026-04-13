package com.segurohogar.backend.facade;

import com.segurohogar.backend.controller.dto.CodeLabelResponse;
import com.segurohogar.backend.controller.dto.ConteoEstadoResolucionResponse;
import com.segurohogar.backend.controller.dto.EstadisticasPartesResponse;
import com.segurohogar.backend.controller.dto.EvidenciaResumenResponse;
import com.segurohogar.backend.controller.dto.GuardarParteRequest;
import com.segurohogar.backend.controller.dto.ParteDetalleResponse;
import com.segurohogar.backend.controller.dto.ParteResumenResponse;
import com.segurohogar.backend.controller.dto.TimelineStepResponse;
import com.segurohogar.backend.models.EvidenciaEntity;
import com.segurohogar.backend.models.FormFieldDefinition;
import com.segurohogar.backend.models.ParteEntity;
import com.segurohogar.backend.models.TipoIncidente;
import com.segurohogar.backend.service.DetalleIncidenteService;
import com.segurohogar.backend.service.FormularioCatalogService;
import com.segurohogar.backend.service.GuardarParteCommand;
import com.segurohogar.backend.service.ParteService;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ParteFacade {

	private final ParteService parteService;
	private final DetalleIncidenteService detalleIncidenteService;
	private final FormularioCatalogService formularioCatalogService;

	public ParteFacade(
		ParteService parteService,
		DetalleIncidenteService detalleIncidenteService,
		FormularioCatalogService formularioCatalogService
	) {
		this.parteService = parteService;
		this.detalleIncidenteService = detalleIncidenteService;
		this.formularioCatalogService = formularioCatalogService;
	}

	public ParteDetalleResponse crearParte(GuardarParteRequest request) {
		return mapDetalle(parteService.createParte(mapCommand(request)));
	}

	public ParteDetalleResponse actualizarParte(Long id, GuardarParteRequest request) {
		return mapDetalle(parteService.updateParte(id, mapCommand(request)));
	}

	public ParteDetalleResponse obtenerParte(Long id) {
		return mapDetalle(parteService.getParte(id));
	}

	public List<ParteResumenResponse> listarPartes() {
		return parteService.listPartes().stream().map(this::mapResumen).toList();
	}

	public EstadisticasPartesResponse obtenerEstadisticas() {
		EstadisticasPartesResponse source = parteService.getEstadisticas();
		List<ConteoEstadoResolucionResponse> counts = source.resolutionCounts().stream()
			.map(count -> new ConteoEstadoResolucionResponse(count.code(), count.label(), count.count()))
			.toList();
		return new EstadisticasPartesResponse(
			source.total(),
			source.activos(),
			source.resueltos(),
			source.enEspera(),
			counts
		);
	}

	public EvidenciaResumenResponse subirEvidencia(Long id, String codigoVista, MultipartFile archivo) {
		return mapEvidencia(parteService.saveEvidence(id, codigoVista, archivo));
	}

	public EvidenciaEntity obtenerArchivoEvidencia(Long id, String codigoVista) {
		return parteService.getEvidence(id, codigoVista);
	}

	private GuardarParteCommand mapCommand(GuardarParteRequest request) {
		return new GuardarParteCommand(
			request.tipoIncidente(),
			request.fechaSuceso(),
			request.horaSuceso(),
			request.direccion(),
			request.descripcion(),
			request.elementoDanado(),
			request.nombreContacto(),
			request.telefonoContacto(),
			request.observaciones(),
			request.specificAnswers()
		);
	}

	private ParteDetalleResponse mapDetalle(ParteEntity parte) {
		TipoIncidente tipo = parte.getTipoIncidente();
		DetalleIncidenteService.DetalleIncidenteData detalleIncidente = detalleIncidenteService.buildDetalle(parte);
		List<FormFieldDefinition> orderedFields = formularioCatalogService.getStrategy(tipo).getSpecificFields();
		Map<String, String> answersByCode = parte.getRespuestasEspecificas().stream()
			.collect(Collectors.toMap(
				respuesta -> respuesta.getCodigoCampo(),
				respuesta -> respuesta.getValor(),
				(left, right) -> right,
				LinkedHashMap::new
			));
		LinkedHashMap<String, String> orderedAnswers = new LinkedHashMap<>();
		for (FormFieldDefinition field : orderedFields) {
			if (answersByCode.containsKey(field.code())) {
				orderedAnswers.put(field.code(), answersByCode.get(field.code()));
			}
		}

		Map<String, Integer> photoOrder = formularioCatalogService.getStrategy(tipo).getPhotoRequirements().stream()
			.map(photo -> photo.code())
			.collect(Collectors.toMap(Function.identity(), code -> formularioCatalogService.getStrategy(tipo).getPhotoRequirements().indexOf(
				formularioCatalogService.getStrategy(tipo).getPhotoRequirements().stream().filter(photo -> photo.code().equals(code)).findFirst().orElseThrow()
			)));

		List<EvidenciaResumenResponse> evidencias = parte.getEvidencias().stream()
			.sorted(Comparator.comparingInt(evidencia -> photoOrder.getOrDefault(evidencia.getCodigoVista(), Integer.MAX_VALUE)))
			.map(this::mapEvidencia)
			.toList();

		return new ParteDetalleResponse(
			parte.getId(),
			buildReference(parte.getId()),
			tipo,
			tipo.getTitulo(),
			parte.getFechaSuceso(),
			parte.getHoraSuceso(),
			parte.getDireccion(),
			detalleIncidente.ubicacionEnPropiedad(),
			parte.getDescripcion(),
			parte.getElementoDanado(),
			parte.getNombreContacto(),
			parte.getTelefonoContacto(),
			parte.getObservaciones(),
			parte.getEstadoWizard().name(),
			parte.getEstadoResolucion().name(),
			new CodeLabelResponse(detalleIncidente.gravedadEstimada().name(), detalleIncidente.gravedadEstimada().getLabel()),
			new CodeLabelResponse(detalleIncidente.nivelUrgencia().name(), detalleIncidente.nivelUrgencia().getLabel()),
			new CodeLabelResponse(detalleIncidente.estadoIncidente().name(), detalleIncidente.estadoIncidente().getLabel()),
			detalleIncidente.timelineSteps().stream()
				.map(step -> new TimelineStepResponse(step.estado().name(), step.estado().getLabel(), step.visualState()))
				.toList(),
			orderedAnswers,
			evidencias
		);
	}

	private ParteResumenResponse mapResumen(ParteEntity parte) {
		TipoIncidente tipo = parte.getTipoIncidente();
		String tituloParte = tipo.getTitulo() + " - " + parte.getElementoDanado();
		return new ParteResumenResponse(
			parte.getId(),
			buildReference(parte.getId()),
			tipo,
			tipo.getTitulo(),
			tituloParte,
			tipo.getIcono(),
			parte.getFechaSuceso(),
			parte.getDireccion(),
			parte.getEstadoWizard().name(),
			parte.getEstadoResolucion().name()
		);
	}

	private EvidenciaResumenResponse mapEvidencia(EvidenciaEntity evidencia) {
		return new EvidenciaResumenResponse(
			evidencia.getCodigoVista(),
			evidencia.getNombreOriginal(),
			evidencia.getContentType(),
			evidencia.getTamano()
		);
	}

	private String buildReference(Long id) {
		return "INC-%06d".formatted(id);
	}
}

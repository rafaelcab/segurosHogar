package com.segurohogar.backend.service;

import com.segurohogar.backend.controller.dto.ConteoEstadoResolucionResponse;
import com.segurohogar.backend.controller.dto.EstadisticasPartesResponse;
import com.segurohogar.backend.models.EstadoResolucionParte;
import com.segurohogar.backend.models.EstadoWizard;
import com.segurohogar.backend.models.EvidenciaEntity;
import com.segurohogar.backend.models.FormFieldDefinition;
import com.segurohogar.backend.models.ParteEntity;
import com.segurohogar.backend.models.RespuestaEspecificaEntity;
import com.segurohogar.backend.models.TipoIncidente;
import com.segurohogar.backend.repository.EvidenciaRepository;
import com.segurohogar.backend.repository.ParteRepository;
import com.segurohogar.backend.service.exception.NotFoundException;
import com.segurohogar.backend.service.exception.ValidationException;
import com.segurohogar.backend.service.strategy.TipoIncidenteStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ParteService {

	private static final long MAX_FILE_SIZE = 10L * 1024L * 1024L;
	private static final Set<String> SUPPORTED_IMAGE_TYPES = Set.of("image/jpeg", "image/png");

	private final ParteRepository parteRepository;
	private final EvidenciaRepository evidenciaRepository;
	private final FormularioCatalogService formularioCatalogService;

	public ParteService(
		ParteRepository parteRepository,
		EvidenciaRepository evidenciaRepository,
		FormularioCatalogService formularioCatalogService
	) {
		this.parteRepository = parteRepository;
		this.evidenciaRepository = evidenciaRepository;
		this.formularioCatalogService = formularioCatalogService;
	}

	@Transactional
	public ParteEntity createParte(GuardarParteCommand command) {
		validateParte(command);

		ParteEntity parte = new ParteEntity();
		applyParteData(parte, command, true);
		parteRepository.save(parte);
		return getParte(parte.getId());
	}

	@Transactional
	public ParteEntity updateParte(Long id, GuardarParteCommand command) {
		validateParte(command);

		ParteEntity parte = getParte(id);
		boolean tipoChanged = parte.getTipoIncidente() != command.tipoIncidente();
		applyParteData(parte, command, tipoChanged);
		parteRepository.save(parte);
		return getParte(id);
	}

	@Transactional(readOnly = true)
	public ParteEntity getParte(Long id) {
		return parteRepository.findDetailedById(id)
			.orElseThrow(() -> new NotFoundException("No existe un parte con el identificador indicado."));
	}

	@Transactional(readOnly = true)
	public EvidenciaEntity getEvidence(Long parteId, String codigoVista) {
		return evidenciaRepository.findByParteIdAndCodigoVista(parteId, codigoVista)
			.orElseThrow(() -> new NotFoundException("No existe una evidencia para el parte y la vista indicados."));
	}

	@Transactional(readOnly = true)
	public List<ParteEntity> listPartes() {
		return parteRepository.findAllByOrderByIdDesc();
	}

	@Transactional(readOnly = true)
	public EstadisticasPartesResponse getEstadisticas() {
		long enviados = parteRepository.countByEstadoResolucion(EstadoResolucionParte.ENVIADO);
		long enRevision = parteRepository.countByEstadoResolucion(EstadoResolucionParte.EN_REVISION);
		long pendientes = parteRepository.countByEstadoResolucion(EstadoResolucionParte.PENDIENTE_VALIDACION);
		long resueltos = parteRepository.countByEstadoResolucion(EstadoResolucionParte.RESUELTO);
		long total = parteRepository.count();

		return new EstadisticasPartesResponse(
			total,
			enviados + enRevision + pendientes,
			resueltos,
			pendientes,
			List.of(
				new ConteoEstadoResolucionResponse(EstadoResolucionParte.ENVIADO.name(), EstadoResolucionParte.ENVIADO.getLabel(), enviados),
				new ConteoEstadoResolucionResponse(EstadoResolucionParte.EN_REVISION.name(), EstadoResolucionParte.EN_REVISION.getLabel(), enRevision),
				new ConteoEstadoResolucionResponse(EstadoResolucionParte.PENDIENTE_VALIDACION.name(), EstadoResolucionParte.PENDIENTE_VALIDACION.getLabel(), pendientes),
				new ConteoEstadoResolucionResponse(EstadoResolucionParte.RESUELTO.name(), EstadoResolucionParte.RESUELTO.getLabel(), resueltos)
			)
		);
	}

	@Transactional
	public EvidenciaEntity saveEvidence(Long parteId, String codigoVista, MultipartFile archivo) {
		ParteEntity parte = getParte(parteId);
		TipoIncidenteStrategy strategy = formularioCatalogService.getStrategy(parte.getTipoIncidente());
		Map<String, String> errors = new LinkedHashMap<>();

		if (!StringUtils.hasText(codigoVista)) {
			errors.put("codigoVista", "El codigo de vista es obligatorio.");
		} else {
			boolean validCode = strategy.getPhotoRequirements().stream()
				.anyMatch(requirement -> requirement.code().equals(codigoVista));
			if (!validCode) {
				errors.put("codigoVista", "La vista indicada no aplica al tipo de incidente.");
			}
		}

		if (archivo == null || archivo.isEmpty()) {
			errors.put(codigoVista != null ? codigoVista : "archivo", "Debes adjuntar una imagen.");
		}

		String contentType = resolveContentType(archivo);
		if (archivo != null && !archivo.isEmpty() && !SUPPORTED_IMAGE_TYPES.contains(contentType)) {
			errors.put(codigoVista != null ? codigoVista : "archivo", "Solo se permiten imagenes JPG o PNG.");
		}

		if (archivo != null && archivo.getSize() > MAX_FILE_SIZE) {
			errors.put(codigoVista != null ? codigoVista : "archivo", "La imagen supera el tamano maximo de 10 MB.");
		}

		if (!errors.isEmpty()) {
			throw new ValidationException("No se pudo guardar la evidencia.", errors);
		}

		EvidenciaEntity evidencia = evidenciaRepository.findByParteIdAndCodigoVista(parteId, codigoVista)
			.orElseGet(() -> {
				EvidenciaEntity nueva = new EvidenciaEntity();
				nueva.setCodigoVista(codigoVista);
				parte.addEvidencia(nueva);
				return nueva;
			});

		try {
			evidencia.setNombreOriginal(archivo.getOriginalFilename() == null ? codigoVista : archivo.getOriginalFilename());
			evidencia.setContentType(contentType);
			evidencia.setContenido(archivo.getBytes());
			evidencia.setTamano(archivo.getSize());
			evidenciaRepository.save(evidencia);
			parte.setEstadoWizard(resolveEstado(parte));
			parte.setEstadoResolucion(resolveEstadoResolucion(parte, parte.getEstadoResolucion()));
			parteRepository.save(parte);
			return evidencia;
		} catch (IOException ex) {
			throw new ValidationException("No se pudo leer la imagen adjunta.", Map.of(codigoVista, "La imagen no se pudo procesar."));
		}
	}

	private void validateParte(GuardarParteCommand command) {
		Map<String, String> errors = new LinkedHashMap<>();

		if (command.tipoIncidente() == null) {
			errors.put("tipoIncidente", "El tipo de incidente es obligatorio.");
		}
		if (command.fechaSuceso() == null) {
			errors.put("fechaSuceso", "La fecha del suceso es obligatoria.");
		}
		if (command.horaSuceso() == null) {
			errors.put("horaSuceso", "La hora del suceso es obligatoria.");
		}
		if (!StringUtils.hasText(command.direccion())) {
			errors.put("direccion", "La direccion es obligatoria.");
		}
		if (!StringUtils.hasText(command.descripcion())) {
			errors.put("descripcion", "La descripcion es obligatoria.");
		}
		if (!StringUtils.hasText(command.elementoDanado())) {
			errors.put("elementoDanado", "El elemento danado es obligatorio.");
		}
		if (!StringUtils.hasText(command.nombreContacto())) {
			errors.put("nombreContacto", "El nombre de contacto es obligatorio.");
		}
		if (!StringUtils.hasText(command.telefonoContacto())) {
			errors.put("telefonoContacto", "El telefono de contacto es obligatorio.");
		}

		if (command.tipoIncidente() != null) {
			TipoIncidenteStrategy strategy = formularioCatalogService.getStrategy(command.tipoIncidente());
			strategy.validateSpecificAnswers(command.specificAnswers(), errors);
		}

		if (!errors.isEmpty()) {
			throw new ValidationException("Hay errores en los datos del formulario.", errors);
		}
	}

	private void applyParteData(ParteEntity parte, GuardarParteCommand command, boolean clearEvidence) {
		parte.setTipoIncidente(command.tipoIncidente());
		parte.setFechaSuceso(command.fechaSuceso());
		parte.setHoraSuceso(command.horaSuceso());
		parte.setDireccion(normalize(command.direccion()));
		parte.setDescripcion(normalize(command.descripcion()));
		parte.setElementoDanado(normalize(command.elementoDanado()));
		parte.setNombreContacto(normalize(command.nombreContacto()));
		parte.setTelefonoContacto(normalize(command.telefonoContacto()));
		parte.setObservaciones(normalizeNullable(command.observaciones()));
		parte.clearRespuestasEspecificas();

		List<FormFieldDefinition> fields = formularioCatalogService.getStrategy(command.tipoIncidente()).getSpecificFields();
		Map<String, String> answers = command.specificAnswers() == null ? Map.of() : command.specificAnswers();
		for (FormFieldDefinition field : fields) {
			String value = answers.get(field.code());
			if (!StringUtils.hasText(value)) {
				continue;
			}
			RespuestaEspecificaEntity respuesta = new RespuestaEspecificaEntity();
			respuesta.setCodigoCampo(field.code());
			respuesta.setValor(value.trim());
			parte.addRespuestaEspecifica(respuesta);
		}

		if (clearEvidence) {
			parte.clearEvidencias();
		}

		parte.setEstadoWizard(resolveEstado(parte));
		parte.setEstadoResolucion(resolveEstadoResolucion(parte, parte.getEstadoResolucion()));
	}

	private EstadoWizard resolveEstado(ParteEntity parte) {
		TipoIncidenteStrategy strategy = formularioCatalogService.getStrategy(parte.getTipoIncidente());
		Set<String> requiredCodes = strategy.getPhotoRequirements().stream()
			.map(requirement -> requirement.code())
			.collect(Collectors.toSet());
		Set<String> uploadedCodes = parte.getEvidencias().stream()
			.map(EvidenciaEntity::getCodigoVista)
			.collect(Collectors.toSet());
		return uploadedCodes.containsAll(requiredCodes) ? EstadoWizard.PASO_3_COMPLETADO : EstadoWizard.PASO_2_COMPLETADO;
	}

	private EstadoResolucionParte resolveEstadoResolucion(ParteEntity parte, EstadoResolucionParte currentState) {
		EstadoWizard wizardState = resolveEstado(parte);
		if (wizardState != EstadoWizard.PASO_3_COMPLETADO) {
			return EstadoResolucionParte.PENDIENTE_VALIDACION;
		}
		if (currentState == null || currentState == EstadoResolucionParte.PENDIENTE_VALIDACION) {
			return EstadoResolucionParte.ENVIADO;
		}
		return currentState;
	}

	private String normalize(String value) {
		return value.trim();
	}

	private String normalizeNullable(String value) {
		return StringUtils.hasText(value) ? value.trim() : null;
	}

	private String resolveContentType(MultipartFile archivo) {
		if (archivo == null) {
			return "";
		}
		if (StringUtils.hasText(archivo.getContentType())) {
			return archivo.getContentType().toLowerCase(Locale.ROOT);
		}
		String filename = archivo.getOriginalFilename();
		if (!StringUtils.hasText(filename)) {
			return "";
		}
		String lower = filename.toLowerCase(Locale.ROOT);
		if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
			return "image/jpeg";
		}
		if (lower.endsWith(".png")) {
			return "image/png";
		}
		return "";
	}
}

package com.segurohogar.frontend.controller;

import com.segurohogar.frontend.client.BackendApiException;
import com.segurohogar.frontend.client.SegurohogarBackendClient;
import com.segurohogar.frontend.client.dto.EvidenciaResumenDto;
import com.segurohogar.frontend.client.dto.FormFieldDto;
import com.segurohogar.frontend.client.dto.FormularioDefinicionDto;
import com.segurohogar.frontend.client.dto.FormularioTipoDto;
import com.segurohogar.frontend.client.dto.GuardarParteRequestDto;
import com.segurohogar.frontend.client.dto.ParteDetalleDto;
import com.segurohogar.frontend.client.dto.PhotoRequirementDto;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/formulario")
public class FormularioWizardController {

	private final SegurohogarBackendClient backendClient;

	public FormularioWizardController(SegurohogarBackendClient backendClient) {
		this.backendClient = backendClient;
	}

	@GetMapping
	public String redirectToWizard() {
		return "redirect:/formulario/paso-1";
	}

	@GetMapping("/paso-1")
	public String mostrarPaso1(@RequestParam(required = false) String tipo, Model model) {
		model.addAttribute("tipos", backendClient.listarTipos());
		model.addAttribute("selectedTipo", tipo);
		return "form-paso1";
	}

	@GetMapping("/paso-2")
	public String mostrarPaso2(
		@RequestParam String tipo,
		@RequestParam(required = false) Long parteId,
		Model model
	) {
		try {
			if (parteId != null) {
				ParteDetalleDto parte = backendClient.obtenerParte(parteId);
				return populatePaso2(model, parte.tipoIncidente(), parte.id(), backendClient.obtenerDefinicion(parte.tipoIncidente()), toValuesMap(parte), Map.of());
			}
			return populatePaso2(model, tipo, null, backendClient.obtenerDefinicion(tipo), new LinkedHashMap<>(), Map.of());
		} catch (BackendApiException ex) {
			throw mapBackendException(ex);
		}
	}

	@PostMapping("/paso-2")
	public String guardarPaso2(@RequestParam Map<String, String> params, Model model) {
		String tipo = params.get("tipoIncidente");
		Long parteId = parseParteId(params.get("parteId"));
		Map<String, String> formValues = new LinkedHashMap<>(params);
		GuardarParteRequestDto request = new GuardarParteRequestDto(
			tipo,
			params.get("fechaSuceso"),
			params.get("horaSuceso"),
			params.get("direccion"),
			params.get("descripcion"),
			params.get("elementoDanado"),
			params.get("nombreContacto"),
			params.get("telefonoContacto"),
			params.get("observaciones"),
			extractSpecificAnswers(params)
		);

		try {
			ParteDetalleDto parte = parteId == null
				? backendClient.crearParte(request)
				: backendClient.actualizarParte(parteId, request);
			return "redirect:/formulario/paso-3/" + parte.id();
		} catch (BackendApiException ex) {
			if (ex.getStatusCode().value() == HttpStatus.BAD_REQUEST.value()) {
				return populatePaso2(model, tipo, parteId, backendClient.obtenerDefinicion(tipo), formValues, ex.getFieldErrors());
			}
			throw mapBackendException(ex);
		}
	}

	@GetMapping("/paso-3/{parteId}")
	public String mostrarPaso3(@PathVariable Long parteId, Model model) {
		return renderPaso3(model, parteId, Map.of());
	}

	@PostMapping("/paso-3/{parteId}")
	public String guardarPaso3(@PathVariable Long parteId, MultipartRequest request, RedirectAttributes redirectAttributes, Model model) {
		ParteDetalleDto parte;
		FormularioDefinicionDto definicion;
		try {
			parte = backendClient.obtenerParte(parteId);
			definicion = backendClient.obtenerDefinicion(parte.tipoIncidente());
		} catch (BackendApiException ex) {
			throw mapBackendException(ex);
		}

		Map<String, EvidenciaResumenDto> existing = indexEvidencias(parte);
		LinkedHashMap<String, String> fieldErrors = new LinkedHashMap<>();

		for (PhotoRequirementDto requirement : definicion.photoRequirements()) {
			MultipartFile file = request.getFile(fileInputName(requirement.code()));
			if ((file == null || file.isEmpty()) && !existing.containsKey(requirement.code())) {
				fieldErrors.put(requirement.code(), "Debes adjuntar esta fotografia.");
			}
		}

		for (PhotoRequirementDto requirement : definicion.photoRequirements()) {
			MultipartFile file = request.getFile(fileInputName(requirement.code()));
			if (file == null || file.isEmpty()) {
				continue;
			}
			try {
				backendClient.subirEvidencia(parteId, requirement.code(), file);
			} catch (BackendApiException ex) {
				if (ex.getStatusCode().value() == HttpStatus.BAD_REQUEST.value()) {
					fieldErrors.put(requirement.code(), firstErrorMessage(ex, requirement.code()));
				} else {
					throw mapBackendException(ex);
				}
			}
		}

		if (!fieldErrors.isEmpty()) {
			return renderPaso3(model, parteId, fieldErrors);
		}

		redirectAttributes.addFlashAttribute("successMessage", "El parte se ha creado correctamente.");
		return "redirect:/dashboard";
	}

	@GetMapping("/")
	public String redirectSlash() {
		return "redirect:/formulario/paso-1";
	}

	private String populatePaso2(
		Model model,
		String tipo,
		Long parteId,
		FormularioDefinicionDto definicion,
		Map<String, String> formValues,
		Map<String, String> fieldErrors
	) {
		List<FormularioTipoDto> tipos = backendClient.listarTipos();
		FormularioTipoDto tipoSeleccionado = tipos.stream()
			.filter(item -> item.code().equals(tipo))
			.findFirst()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de incidente invalido."));

		model.addAttribute("tipos", tipos);
		model.addAttribute("tipo", tipo);
		model.addAttribute("tipoSeleccionado", tipoSeleccionado);
		model.addAttribute("parteId", parteId);
		model.addAttribute("commonFields", definicion.commonFields());
		model.addAttribute("specificFields", definicion.specificFields());
		model.addAttribute("formValues", formValues);
		model.addAttribute("fieldErrors", fieldErrors);
		return "form-paso2";
	}

	private String renderPaso3(Model model, Long parteId, Map<String, String> fieldErrors) {
		try {
			ParteDetalleDto parte = backendClient.obtenerParte(parteId);
			FormularioDefinicionDto definicion = backendClient.obtenerDefinicion(parte.tipoIncidente());
			Map<String, EvidenciaResumenDto> evidencias = indexEvidencias(parte);
			model.addAttribute("parte", parte);
			model.addAttribute("photoRequirements", definicion.photoRequirements());
			model.addAttribute("uploadedByCode", evidencias);
			model.addAttribute("uploadedCount", evidencias.size());
			model.addAttribute("requiredCount", definicion.photoRequirements().size());
			model.addAttribute("fieldErrors", fieldErrors);
			return "form-paso3";
		} catch (BackendApiException ex) {
			throw mapBackendException(ex);
		}
	}

	private Map<String, String> extractSpecificAnswers(Map<String, String> params) {
		LinkedHashMap<String, String> answers = new LinkedHashMap<>();
		params.forEach((key, value) -> {
			if (key.startsWith("spec__")) {
				answers.put(key.substring("spec__".length()), value);
			}
		});
		return answers;
	}

	private Map<String, String> toValuesMap(ParteDetalleDto parte) {
		LinkedHashMap<String, String> values = new LinkedHashMap<>();
		values.put("fechaSuceso", parte.fechaSuceso());
		values.put("horaSuceso", parte.horaSuceso());
		values.put("direccion", parte.direccion());
		values.put("descripcion", parte.descripcion());
		values.put("elementoDanado", parte.elementoDanado());
		values.put("nombreContacto", parte.nombreContacto());
		values.put("telefonoContacto", parte.telefonoContacto());
		values.put("observaciones", Optional.ofNullable(parte.observaciones()).orElse(""));
		parte.specificAnswers().forEach((key, value) -> values.put("spec__" + key, value));
		return values;
	}

	private Map<String, EvidenciaResumenDto> indexEvidencias(ParteDetalleDto parte) {
		return parte.evidencias().stream()
			.collect(Collectors.toMap(EvidenciaResumenDto::codigoVista, evidencia -> evidencia, (left, right) -> right, LinkedHashMap::new));
	}

	private Long parseParteId(String rawValue) {
		if (!StringUtils.hasText(rawValue)) {
			return null;
		}
		try {
			return Long.parseLong(rawValue);
		} catch (NumberFormatException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El identificador del parte no es valido.");
		}
	}

	private String fileInputName(String code) {
		return "file__" + code;
	}

	private String firstErrorMessage(BackendApiException ex, String fallbackKey) {
		if (ex.getFieldErrors().containsKey(fallbackKey)) {
			return ex.getFieldErrors().get(fallbackKey);
		}
		return ex.getFieldErrors().values().stream().findFirst().orElse(ex.getMessage());
	}

	private ResponseStatusException mapBackendException(BackendApiException ex) {
		return new ResponseStatusException(HttpStatus.valueOf(ex.getStatusCode().value()), ex.getMessage(), ex);
	}
}

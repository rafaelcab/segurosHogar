package com.segurohogar.backend.controller;

import com.segurohogar.backend.controller.dto.EstadisticasPartesResponse;
import com.segurohogar.backend.controller.dto.EvidenciaResumenResponse;
import com.segurohogar.backend.controller.dto.GuardarParteRequest;
import com.segurohogar.backend.controller.dto.ParteDetalleResponse;
import com.segurohogar.backend.controller.dto.ParteResumenResponse;
import com.segurohogar.backend.facade.ParteFacade;
import com.segurohogar.backend.models.EvidenciaEntity;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/partes")
public class ParteController {

	private final ParteFacade parteFacade;

	public ParteController(ParteFacade parteFacade) {
		this.parteFacade = parteFacade;
	}

	@PostMapping
	public ParteDetalleResponse crearParte(@RequestBody GuardarParteRequest request) {
		return parteFacade.crearParte(request);
	}

	@PutMapping("/{id}")
	public ParteDetalleResponse actualizarParte(@PathVariable Long id, @RequestBody GuardarParteRequest request) {
		return parteFacade.actualizarParte(id, request);
	}

	@GetMapping("/{id}")
	public ParteDetalleResponse obtenerParte(@PathVariable Long id) {
		return parteFacade.obtenerParte(id);
	}

	@GetMapping("/{id}/evidencias/{codigoVista}/archivo")
	public ResponseEntity<byte[]> obtenerArchivoEvidencia(@PathVariable Long id, @PathVariable String codigoVista) {
		EvidenciaEntity evidencia = parteFacade.obtenerArchivoEvidencia(id, codigoVista);
		MediaType contentType = MediaType.APPLICATION_OCTET_STREAM;
		if (evidencia.getContentType() != null && !evidencia.getContentType().isBlank()) {
			contentType = MediaType.parseMediaType(evidencia.getContentType());
		}

		return ResponseEntity.ok()
			.contentType(contentType)
			.contentLength(evidencia.getTamano())
			.header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(evidencia.getNombreOriginal()).build().toString())
			.body(evidencia.getContenido());
	}

	@GetMapping
	public List<ParteResumenResponse> listarPartes() {
		return parteFacade.listarPartes();
	}

	@GetMapping("/estadisticas")
	public EstadisticasPartesResponse obtenerEstadisticas() {
		return parteFacade.obtenerEstadisticas();
	}

	@PostMapping(path = "/{id}/evidencias", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public EvidenciaResumenResponse subirEvidencia(
		@PathVariable Long id,
		@RequestParam String codigoVista,
		@RequestParam("archivo") MultipartFile archivo
	) {
		return parteFacade.subirEvidencia(id, codigoVista, archivo);
	}
}

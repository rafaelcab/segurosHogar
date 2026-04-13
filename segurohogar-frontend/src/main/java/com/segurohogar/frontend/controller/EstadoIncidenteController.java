package com.segurohogar.frontend.controller;

import com.segurohogar.frontend.client.BackendApiException;
import com.segurohogar.frontend.client.SegurohogarBackendClient;
import com.segurohogar.frontend.client.dto.ParteDetalleDto;
import com.segurohogar.frontend.client.dto.TimelineStepDto;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class EstadoIncidenteController {

	private final SegurohogarBackendClient backendClient;

	public EstadoIncidenteController(SegurohogarBackendClient backendClient) {
		this.backendClient = backendClient;
	}

	@GetMapping("/estado-incidente/{parteId}")
	public String mostrarEstadoIncidente(@PathVariable Long parteId, Model model) {
		try {
			ParteDetalleDto parte = backendClient.obtenerParte(parteId);
			model.addAttribute("claim", parte);
			model.addAttribute("hasEvidence", !parte.evidencias().isEmpty());
			model.addAttribute("galleryCount", parte.evidencias().size());
			model.addAttribute("timelineFillPercent", resolveTimelineFillPercent(parte));
			return "estado-incidente";
		} catch (BackendApiException ex) {
			throw new ResponseStatusException(HttpStatus.valueOf(ex.getStatusCode().value()), ex.getMessage(), ex);
		}
	}

	@GetMapping("/estado-incidente/{parteId}/evidencias/{codigoVista}")
	public ResponseEntity<byte[]> obtenerArchivoEvidencia(@PathVariable Long parteId, @PathVariable String codigoVista) {
		try {
			ResponseEntity<byte[]> response = backendClient.descargarEvidencia(parteId, codigoVista);
			ResponseEntity.BodyBuilder bodyBuilder = ResponseEntity.status(response.getStatusCode());
			if (response.getHeaders().getContentType() != null) {
				bodyBuilder.contentType(response.getHeaders().getContentType());
			}
			if (response.getHeaders().getContentLength() >= 0) {
				bodyBuilder.contentLength(response.getHeaders().getContentLength());
			}
			String contentDisposition = response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION);
			if (contentDisposition != null) {
				bodyBuilder.header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition);
			}
			return bodyBuilder.body(response.getBody());
		} catch (BackendApiException ex) {
			throw new ResponseStatusException(HttpStatus.valueOf(ex.getStatusCode().value()), ex.getMessage(), ex);
		}
	}

	private int resolveTimelineFillPercent(ParteDetalleDto parte) {
		int activeIndex = 0;
		for (int i = 0; i < parte.timelineSteps().size(); i++) {
			TimelineStepDto step = parte.timelineSteps().get(i);
			if ("active".equals(step.visualState())) {
				activeIndex = i;
				break;
			}
		}
		return switch (activeIndex) {
			case 0 -> 0;
			case 1 -> 33;
			case 2 -> 66;
			default -> 100;
		};
	}
}

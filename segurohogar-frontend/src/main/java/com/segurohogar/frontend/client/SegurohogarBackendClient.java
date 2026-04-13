package com.segurohogar.frontend.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.segurohogar.frontend.client.dto.BackendApiErrorResponse;
import com.segurohogar.frontend.client.dto.EstadisticasPartesDto;
import com.segurohogar.frontend.client.dto.EvidenciaResumenDto;
import com.segurohogar.frontend.client.dto.FormularioDefinicionDto;
import com.segurohogar.frontend.client.dto.FormularioTipoDto;
import com.segurohogar.frontend.client.dto.GuardarParteRequestDto;
import com.segurohogar.frontend.client.dto.ParteDetalleDto;
import com.segurohogar.frontend.client.dto.ParteResumenDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ContentDisposition;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Component
public class SegurohogarBackendClient {

	private static final ParameterizedTypeReference<List<FormularioTipoDto>> TIPOS_RESPONSE = new ParameterizedTypeReference<>() {
	};
	private static final ParameterizedTypeReference<List<ParteResumenDto>> PARTES_RESPONSE = new ParameterizedTypeReference<>() {
	};

	private final RestClient restClient;
	private final ObjectMapper objectMapper;

	public SegurohogarBackendClient(RestClient segurohogarBackendRestClient, ObjectMapper objectMapper) {
		this.restClient = segurohogarBackendRestClient;
		this.objectMapper = objectMapper;
	}

	public List<FormularioTipoDto> listarTipos() {
		return restClient.get()
			.uri("/api/formularios/tipos")
			.retrieve()
			.onStatus(status -> status.isError(), this::handleError)
			.body(TIPOS_RESPONSE);
	}

	public FormularioDefinicionDto obtenerDefinicion(String tipo) {
		return restClient.get()
			.uri("/api/formularios/tipos/{tipo}/definicion", tipo)
			.retrieve()
			.onStatus(status -> status.isError(), this::handleError)
			.body(FormularioDefinicionDto.class);
	}

	public ParteDetalleDto crearParte(GuardarParteRequestDto request) {
		return restClient.post()
			.uri("/api/partes")
			.contentType(MediaType.APPLICATION_JSON)
			.body(request)
			.retrieve()
			.onStatus(status -> status.isError(), this::handleError)
			.body(ParteDetalleDto.class);
	}

	public ParteDetalleDto actualizarParte(Long parteId, GuardarParteRequestDto request) {
		return restClient.put()
			.uri("/api/partes/{id}", parteId)
			.contentType(MediaType.APPLICATION_JSON)
			.body(request)
			.retrieve()
			.onStatus(status -> status.isError(), this::handleError)
			.body(ParteDetalleDto.class);
	}

	public ParteDetalleDto obtenerParte(Long parteId) {
		return restClient.get()
			.uri("/api/partes/{id}", parteId)
			.retrieve()
			.onStatus(status -> status.isError(), this::handleError)
			.body(ParteDetalleDto.class);
	}

	public ResponseEntity<byte[]> descargarEvidencia(Long parteId, String codigoVista) {
		ResponseEntity<byte[]> response = restClient.get()
			.uri("/api/partes/{id}/evidencias/{codigoVista}/archivo", parteId, codigoVista)
			.retrieve()
			.onStatus(status -> status.isError(), this::handleError)
			.toEntity(byte[].class);

		String filename = null;
		String dispositionHeader = response.getHeaders().getFirst(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION);
		if (dispositionHeader != null) {
			filename = ContentDisposition.parse(dispositionHeader).getFilename();
		}

		ResponseEntity.BodyBuilder bodyBuilder = ResponseEntity.status(response.getStatusCode());
		if (response.getHeaders().getContentType() != null) {
			bodyBuilder.contentType(response.getHeaders().getContentType());
		}
		if (response.getHeaders().getContentLength() >= 0) {
			bodyBuilder.contentLength(response.getHeaders().getContentLength());
		}
		bodyBuilder.header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(
			filename == null || filename.isBlank() ? codigoVista : filename
		).build().toString());
		return bodyBuilder.body(response.getBody());
	}

	public List<ParteResumenDto> listarPartes() {
		return restClient.get()
			.uri("/api/partes")
			.retrieve()
			.onStatus(status -> status.isError(), this::handleError)
			.body(PARTES_RESPONSE);
	}

	public EstadisticasPartesDto obtenerEstadisticasPartes() {
		return restClient.get()
			.uri("/api/partes/estadisticas")
			.retrieve()
			.onStatus(status -> status.isError(), this::handleError)
			.body(EstadisticasPartesDto.class);
	}

	public EvidenciaResumenDto subirEvidencia(Long parteId, String codigoVista, MultipartFile archivo) {
		MultipartBodyBuilder bodyBuilder = new MultipartBodyBuilder();
		bodyBuilder.part("codigoVista", codigoVista);
		bodyBuilder.part("archivo", archivo.getResource())
			.filename(archivo.getOriginalFilename())
			.contentType(MediaType.parseMediaType(archivo.getContentType() == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : archivo.getContentType()));

		return restClient.post()
			.uri("/api/partes/{id}/evidencias", parteId)
			.contentType(MediaType.MULTIPART_FORM_DATA)
			.body(bodyBuilder.build())
			.retrieve()
			.onStatus(status -> status.isError(), this::handleError)
			.body(EvidenciaResumenDto.class);
	}

	private void handleError(org.springframework.http.HttpRequest request, ClientHttpResponse response) throws IOException {
		String body = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
		BackendApiErrorResponse error = parseError(body);
		throw new BackendApiException(
			response.getStatusCode(),
			error.message() == null || error.message().isBlank() ? "La operacion con el backend ha fallado." : error.message(),
			error.fieldErrors() == null ? Map.of() : error.fieldErrors()
		);
	}

	private BackendApiErrorResponse parseError(String body) {
		if (body == null || body.isBlank()) {
			return new BackendApiErrorResponse("La operacion con el backend ha fallado.", Map.of());
		}
		try {
			return objectMapper.readValue(body, BackendApiErrorResponse.class);
		} catch (IOException ex) {
			return new BackendApiErrorResponse(body, Map.of());
		}
	}
}

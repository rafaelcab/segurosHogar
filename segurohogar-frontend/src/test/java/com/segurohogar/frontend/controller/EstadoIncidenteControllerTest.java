package com.segurohogar.frontend.controller;

import com.segurohogar.frontend.client.SegurohogarBackendClient;
import com.segurohogar.frontend.client.dto.CodeLabelDto;
import com.segurohogar.frontend.client.dto.EvidenciaResumenDto;
import com.segurohogar.frontend.client.dto.ParteDetalleDto;
import com.segurohogar.frontend.client.dto.TimelineStepDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(EstadoIncidenteController.class)
class EstadoIncidenteControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private SegurohogarBackendClient backendClient;

	@Test
	void shouldRenderIncidentStateWithRealSummaryAndEvidenceGallery() throws Exception {
		when(backendClient.obtenerParte(7L)).thenReturn(sampleParteDetalle());

		mockMvc.perform(get("/estado-incidente/7"))
			.andExpect(status().isOk())
			.andExpect(view().name("estado-incidente"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Resumen de la incidencia")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("INC-000007")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Galeria de evidencias")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("/estado-incidente/7/evidencias/vista_general_estancia")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Pendiente de Validacion")));
	}

	@Test
	void shouldProxyEvidenceContentFromBackend() throws Exception {
		when(backendClient.descargarEvidencia(7L, "vista_general_estancia")).thenReturn(
			ResponseEntity.ok()
				.contentType(MediaType.IMAGE_JPEG)
				.contentLength(3)
				.header("Content-Disposition", "inline; filename=\"general.jpg\"")
				.body("jpg".getBytes())
		);

		mockMvc.perform(get("/estado-incidente/7/evidencias/vista_general_estancia"))
			.andExpect(status().isOk())
			.andExpect(header().string("Content-Disposition", "inline; filename=\"general.jpg\""))
			.andExpect(content().contentType(MediaType.IMAGE_JPEG))
			.andExpect(content().bytes("jpg".getBytes()));
	}

	private ParteDetalleDto sampleParteDetalle() {
		return new ParteDetalleDto(
			7L,
			"INC-000007",
			"INUNDACION_FUGA_AGUA",
			"Danos por inundacion o fuga de agua",
			"2026-04-13",
			"10:15:00",
			"Calle Mayor 12",
			"salon",
			"Se ha inundado el salon y parte del pasillo.",
			"Suelo",
			"Ana Perez",
			"+34600000000",
			"Observaciones de prueba",
			"PASO_3_COMPLETADO",
			"PENDIENTE_VALIDACION",
			new CodeLabelDto("ALTA", "Alta"),
			new CodeLabelDto("INMEDIATA", "Inmediata"),
			new CodeLabelDto("PENDIENTE_VALIDACION", "Pendiente de Validacion"),
			List.of(
				new TimelineStepDto("ENVIADO", "Enviado", "done"),
				new TimelineStepDto("PENDIENTE_VALIDACION", "Pendiente de Validacion", "active"),
				new TimelineStepDto("EN_REVISION", "En revision", "pending"),
				new TimelineStepDto("RESUELTO", "Resuelto", "pending")
			),
			Map.of("origenAgua", "red_general"),
			List.of(
				new EvidenciaResumenDto("vista_general_estancia", "general.jpg", "image/jpeg", 120),
				new EvidenciaResumenDto("origen_agua", "origen.jpg", "image/jpeg", 160)
			)
		);
	}
}

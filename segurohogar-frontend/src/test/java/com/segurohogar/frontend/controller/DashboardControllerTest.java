package com.segurohogar.frontend.controller;

import com.segurohogar.frontend.client.SegurohogarBackendClient;
import com.segurohogar.frontend.client.dto.ConteoEstadoResolucionDto;
import com.segurohogar.frontend.client.dto.EstadisticasPartesDto;
import com.segurohogar.frontend.client.dto.ParteResumenDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest({DashboardController.class, HomeController.class})
class DashboardControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private SegurohogarBackendClient backendClient;

	@Test
	void shouldRenderDashboardWithStatsClaimsAndFlashMessage() throws Exception {
		when(backendClient.obtenerEstadisticasPartes()).thenReturn(new EstadisticasPartesDto(
			2,
			2,
			0,
			1,
			List.of(
				new ConteoEstadoResolucionDto("ENVIADO", "Enviado", 1),
				new ConteoEstadoResolucionDto("EN_REVISION", "En Revision", 0),
				new ConteoEstadoResolucionDto("PENDIENTE_VALIDACION", "Pendiente de Validacion", 1),
				new ConteoEstadoResolucionDto("RESUELTO", "Resuelto", 0)
			)
		));
		when(backendClient.listarPartes()).thenReturn(List.of(
			new ParteResumenDto(9L, "INC-000009", "INUNDACION_FUGA_AGUA", "Danos por inundacion o fuga de agua", "Danos por inundacion o fuga de agua - Suelo", "flood", "2026-04-12", "Calle Mayor 12", "PASO_3_COMPLETADO", "ENVIADO")
		));

		mockMvc.perform(get("/dashboard").flashAttr("successMessage", "El parte se ha creado correctamente."))
			.andExpect(status().isOk())
			.andExpect(view().name("dashboard"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("El parte se ha creado correctamente.")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Danos por inundacion o fuga de agua - Suelo")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("INC-000009")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("/estado-incidente/9")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Crear nuevo parte")));
	}

	@Test
	void shouldRenderEmptyDashboardState() throws Exception {
		when(backendClient.obtenerEstadisticasPartes()).thenReturn(new EstadisticasPartesDto(
			0,
			0,
			0,
			0,
			List.of(
				new ConteoEstadoResolucionDto("ENVIADO", "Enviado", 0),
				new ConteoEstadoResolucionDto("EN_REVISION", "En Revision", 0),
				new ConteoEstadoResolucionDto("PENDIENTE_VALIDACION", "Pendiente de Validacion", 0),
				new ConteoEstadoResolucionDto("RESUELTO", "Resuelto", 0)
			)
		));
		when(backendClient.listarPartes()).thenReturn(List.of());

		mockMvc.perform(get("/dashboard"))
			.andExpect(status().isOk())
			.andExpect(view().name("dashboard"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Aun no tienes partes creados")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Crear mi primer parte")));
	}

	@Test
	void shouldRedirectRootToDashboard() throws Exception {
		mockMvc.perform(get("/"))
			.andExpect(status().is3xxRedirection())
			.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/dashboard"));
	}
}

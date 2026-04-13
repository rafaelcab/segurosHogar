package com.segurohogar.frontend.controller;

import com.segurohogar.frontend.client.BackendApiException;
import com.segurohogar.frontend.client.SegurohogarBackendClient;
import com.segurohogar.frontend.client.dto.EvidenciaResumenDto;
import com.segurohogar.frontend.client.dto.FormFieldDto;
import com.segurohogar.frontend.client.dto.FieldOptionDto;
import com.segurohogar.frontend.client.dto.FormularioDefinicionDto;
import com.segurohogar.frontend.client.dto.FormularioTipoDto;
import com.segurohogar.frontend.client.dto.CodeLabelDto;
import com.segurohogar.frontend.client.dto.ParteDetalleDto;
import com.segurohogar.frontend.client.dto.PhotoRequirementDto;
import com.segurohogar.frontend.client.dto.TimelineStepDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(FormularioWizardController.class)
class FormularioWizardControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private SegurohogarBackendClient backendClient;

	@Test
	void shouldRenderStepOneWithCatalogFromBackend() throws Exception {
		when(backendClient.listarTipos()).thenReturn(sampleTypes());

		mockMvc.perform(get("/formulario/paso-1"))
			.andExpect(status().isOk())
			.andExpect(view().name("form-paso1"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Rotura de cristal o ventana")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Averia en el bano")));
	}

	@Test
	void shouldRenderStepTwoWithDynamicSpecificQuestions() throws Exception {
		when(backendClient.listarTipos()).thenReturn(sampleTypes());
		when(backendClient.obtenerDefinicion("INUNDACION_FUGA_AGUA")).thenReturn(sampleDefinition());

		mockMvc.perform(get("/formulario/paso-2").param("tipo", "INUNDACION_FUGA_AGUA"))
			.andExpect(status().isOk())
			.andExpect(view().name("form-paso2"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Informacion general")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Origen del agua")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("spec__origenAgua")));
	}

	@Test
	void shouldShowBackendValidationErrorsInStepTwo() throws Exception {
		when(backendClient.obtenerDefinicion("INUNDACION_FUGA_AGUA")).thenReturn(sampleDefinition());
		when(backendClient.listarTipos()).thenReturn(sampleTypes());
		when(backendClient.crearParte(any())).thenThrow(new BackendApiException(
			HttpStatus.BAD_REQUEST,
			"Hay errores en los datos del formulario.",
			Map.of("direccion", "La direccion es obligatoria.")
		));

		mockMvc.perform(post("/formulario/paso-2")
				.param("tipoIncidente", "INUNDACION_FUGA_AGUA")
				.param("fechaSuceso", "2026-04-12")
				.param("horaSuceso", "10:15")
				.param("descripcion", "Descripcion")
				.param("elementoDanado", "Suelo")
				.param("nombreContacto", "Ana Perez")
				.param("telefonoContacto", "+34600000000")
				.param("spec__origenAgua", "red_general")
				.param("spec__zonaAfectada", "salon")
				.param("spec__tiempoEstimadoFuga", "2 horas")
				.param("spec__elementosDanadosEspecificos", "Sofa")
				.param("spec__sigueSaliendoAgua", "true")
				.param("spec__suministroCortado", "false"))
			.andExpect(status().isOk())
			.andExpect(view().name("form-paso2"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("La direccion es obligatoria.")));
	}

	@Test
	void shouldRenderStepThreeWithFileInputsAcceptingImages() throws Exception {
		when(backendClient.obtenerParte(7L)).thenReturn(sampleParte());
		when(backendClient.obtenerDefinicion("INUNDACION_FUGA_AGUA")).thenReturn(sampleDefinition());

		mockMvc.perform(get("/formulario/paso-3/7"))
			.andExpect(status().isOk())
			.andExpect(view().name("form-paso3"))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("accept=\".jpg,.jpeg,.png,image/jpeg,image/png\"")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("origen_agua")));
	}

	@Test
	void shouldUploadThreeFilesAndRedirectBackToStepThree() throws Exception {
		when(backendClient.obtenerParte(9L)).thenReturn(sampleParteWithoutEvidence());
		when(backendClient.obtenerDefinicion("INUNDACION_FUGA_AGUA")).thenReturn(sampleDefinition());

		mockMvc.perform(multipart("/formulario/paso-3/9")
				.file("file__vista_general_estancia", "a".getBytes())
				.file("file__origen_agua", "b".getBytes())
				.file("file__objetos_zona_afectada", "c".getBytes()))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/dashboard"))
			.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash().attribute("successMessage", "El parte se ha creado correctamente."));

		verify(backendClient, times(1)).subirEvidencia(eq(9L), eq("vista_general_estancia"), any());
		verify(backendClient, times(1)).subirEvidencia(eq(9L), eq("origen_agua"), any());
		verify(backendClient, times(1)).subirEvidencia(eq(9L), eq("objetos_zona_afectada"), any());
	}

	private List<FormularioTipoDto> sampleTypes() {
		return List.of(
			new FormularioTipoDto("ROTURA_CRISTAL_VENTANA", "Rotura de cristal o ventana", "Ventanas, puertas o cristales danados.", "window"),
			new FormularioTipoDto("INUNDACION_FUGA_AGUA", "Danos por inundacion o fuga de agua", "Entrada de agua o escapes en la vivienda.", "flood"),
			new FormularioTipoDto("AVERIA_BANO", "Averia en el bano", "Fugas, atascos o roturas en sanitarios.", "plumbing")
		);
	}

	private FormularioDefinicionDto sampleDefinition() {
		return new FormularioDefinicionDto(
			List.of(
				new FormFieldDto("fechaSuceso", "Fecha del suceso", "DATE", true, null, null, List.of()),
				new FormFieldDto("direccion", "Direccion completa", "TEXT", true, "Calle, numero, piso, puerta...", null, List.of())
			),
			List.of(
				new FormFieldDto("origenAgua", "Origen del agua", "SELECT", true, null, null, List.of(
					new FieldOptionDto("red_general", "Tuberia de red general")
				)),
				new FormFieldDto("zonaAfectada", "Zona afectada", "TEXT", true, "Ej: salon", null, List.of()),
				new FormFieldDto("tiempoEstimadoFuga", "Tiempo estimado con fuga", "TEXT", true, "Ej: 2 horas", null, List.of()),
				new FormFieldDto("elementosDanadosEspecificos", "Elementos danados", "TEXTAREA", true, null, null, List.of()),
				new FormFieldDto("sigueSaliendoAgua", "Sigue saliendo agua", "BOOLEAN", true, null, null, List.of()),
				new FormFieldDto("suministroCortado", "Se ha cortado el suministro", "BOOLEAN", true, null, null, List.of())
			),
			List.of(
				new PhotoRequirementDto("vista_general_estancia", "Vista general de la estancia", "Plano amplio", "Descripcion", "zoom_out_map"),
				new PhotoRequirementDto("origen_agua", "Origen del agua", "Detalle", "Descripcion", "water_drop"),
				new PhotoRequirementDto("objetos_zona_afectada", "Objetos o zona afectada", "Danos visibles", "Descripcion", "inventory_2")
			)
		);
	}

	private ParteDetalleDto sampleParte() {
		return new ParteDetalleDto(
			7L,
			"INC-000007",
			"INUNDACION_FUGA_AGUA",
			"Danos por inundacion o fuga de agua",
			"2026-04-12",
			"10:15:00",
			"Calle Mayor 12",
			"salon",
			"Descripcion",
			"Suelo",
			"Ana Perez",
			"+34600000000",
			"Observaciones",
			"PASO_2_COMPLETADO",
			"PENDIENTE_VALIDACION",
			new CodeLabelDto("ALTA", "Alta"),
			new CodeLabelDto("INMEDIATA", "Inmediata"),
			new CodeLabelDto("PENDIENTE_VALIDACION", "Pendiente de Validacion"),
			List.of(
				new TimelineStepDto("ENVIADO", "Enviado", "done"),
				new TimelineStepDto("PENDIENTE_VALIDACION", "Pendiente de Validacion", "active"),
				new TimelineStepDto("EN_REVISION", "En Revision", "pending"),
				new TimelineStepDto("RESUELTO", "Resuelto", "pending")
			),
			Map.of("origenAgua", "red_general"),
			List.of(new EvidenciaResumenDto("vista_general_estancia", "general.jpg", "image/jpeg", 12))
		);
	}

	private ParteDetalleDto sampleParteWithoutEvidence() {
		return new ParteDetalleDto(
			9L,
			"INC-000009",
			"INUNDACION_FUGA_AGUA",
			"Danos por inundacion o fuga de agua",
			"2026-04-12",
			"10:15:00",
			"Calle Mayor 12",
			"salon",
			"Descripcion",
			"Suelo",
			"Ana Perez",
			"+34600000000",
			"Observaciones",
			"PASO_2_COMPLETADO",
			"PENDIENTE_VALIDACION",
			new CodeLabelDto("ALTA", "Alta"),
			new CodeLabelDto("INMEDIATA", "Inmediata"),
			new CodeLabelDto("PENDIENTE_VALIDACION", "Pendiente de Validacion"),
			List.of(
				new TimelineStepDto("ENVIADO", "Enviado", "done"),
				new TimelineStepDto("PENDIENTE_VALIDACION", "Pendiente de Validacion", "active"),
				new TimelineStepDto("EN_REVISION", "En Revision", "pending"),
				new TimelineStepDto("RESUELTO", "Resuelto", "pending")
			),
			Map.of("origenAgua", "red_general"),
			List.of()
		);
	}
}

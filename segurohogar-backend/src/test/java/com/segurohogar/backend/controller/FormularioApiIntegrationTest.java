package com.segurohogar.backend.controller;

import com.segurohogar.backend.models.ParteEntity;
import com.segurohogar.backend.models.TipoIncidente;
import com.segurohogar.backend.repository.ParteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FormularioApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ParteRepository parteRepository;

	@BeforeEach
	void cleanDatabase() {
		parteRepository.deleteAll();
	}

	@Test
	void shouldListTheSixIncidentTypesDefinedInReadme() throws Exception {
		mockMvc.perform(get("/api/formularios/tipos"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(6))
			.andExpect(jsonPath("$[0].code").value(TipoIncidente.ROTURA_CRISTAL_VENTANA.name()))
			.andExpect(jsonPath("$[5].code").value(TipoIncidente.INCENDIO_HUMO_FUEGO.name()));
	}

	@Test
	void shouldReturnDefinitionForIncidentType() throws Exception {
		mockMvc.perform(get("/api/formularios/tipos/{tipo}/definicion", TipoIncidente.INUNDACION_FUGA_AGUA.name()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.commonFields.length()").value(8))
			.andExpect(jsonPath("$.specificFields.length()").value(6))
			.andExpect(jsonPath("$.specificFields[0].code").value("origenAgua"))
			.andExpect(jsonPath("$.photoRequirements.length()").value(3))
			.andExpect(jsonPath("$.photoRequirements[1].code").value("origen_agua"));
	}

	@Test
	void shouldCreateAndPersistGeneralAndSpecificAnswers() throws Exception {
		mockMvc.perform(post("/api/partes")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{
					  "tipoIncidente": "INUNDACION_FUGA_AGUA",
					  "fechaSuceso": "2026-04-12",
					  "horaSuceso": "10:15:00",
					  "direccion": "Calle Mayor 12",
					  "descripcion": "Se ha inundado el salon",
					  "elementoDanado": "Suelo y mueble",
					  "nombreContacto": "Ana Perez",
					  "telefonoContacto": "+34600000000",
					  "observaciones": "El vecino de abajo tambien esta afectado",
					  "specificAnswers": {
					    "origenAgua": "red_general",
					    "zonaAfectada": "salon",
					    "tiempoEstimadoFuga": "2 horas",
					    "elementosDanadosEspecificos": "Sofa y parquet",
					    "sigueSaliendoAgua": "true",
					    "suministroCortado": "false"
					  }
					}
					"""))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.referencia").value(org.hamcrest.Matchers.matchesPattern("INC-\\d{6}")))
			.andExpect(jsonPath("$.tipoIncidente").value("INUNDACION_FUGA_AGUA"))
			.andExpect(jsonPath("$.ubicacionEnPropiedad").value("salon"))
			.andExpect(jsonPath("$.estadoResolucion").value("PENDIENTE_VALIDACION"))
			.andExpect(jsonPath("$.gravedadEstimada.code").value("ALTA"))
			.andExpect(jsonPath("$.nivelUrgencia.code").value("INMEDIATA"))
			.andExpect(jsonPath("$.estadoIncidente.code").value("PENDIENTE_VALIDACION"))
			.andExpect(jsonPath("$.timelineSteps.length()").value(4))
			.andExpect(jsonPath("$.timelineSteps[0].visualState").value("done"))
			.andExpect(jsonPath("$.timelineSteps[1].visualState").value("active"))
			.andExpect(jsonPath("$.specificAnswers.origenAgua").value("red_general"))
			.andExpect(jsonPath("$.specificAnswers.suministroCortado").value("false"));

		assertThat(parteRepository.count()).isEqualTo(1);
		Long parteId = parteRepository.findAll().get(0).getId();
		ParteEntity parte = parteRepository.findDetailedById(parteId).orElseThrow();
		assertThat(parte.getDireccion()).isEqualTo("Calle Mayor 12");
		assertThat(parte.getRespuestasEspecificas()).hasSize(6);
	}

	@Test
	void shouldReplaceSpecificAnswersWithoutDuplicatesOnUpdate() throws Exception {
		Long parteId = createPart();

		mockMvc.perform(put("/api/partes/{id}", parteId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{
					  "tipoIncidente": "INUNDACION_FUGA_AGUA",
					  "fechaSuceso": "2026-04-13",
					  "horaSuceso": "09:30:00",
					  "direccion": "Calle Nueva 99",
					  "descripcion": "Ahora la fuga esta controlada",
					  "elementoDanado": "Parquet",
					  "nombreContacto": "Ana Perez",
					  "telefonoContacto": "+34600000000",
					  "observaciones": "",
					  "specificAnswers": {
					    "origenAgua": "tuberia_privada",
					    "zonaAfectada": "cocina",
					    "tiempoEstimadoFuga": "30 minutos",
					    "elementosDanadosEspecificos": "Armario inferior",
					    "sigueSaliendoAgua": "false",
					    "suministroCortado": "true"
					  }
					}
					"""))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.direccion").value("Calle Nueva 99"))
			.andExpect(jsonPath("$.specificAnswers.origenAgua").value("tuberia_privada"))
			.andExpect(jsonPath("$.specificAnswers.zonaAfectada").value("cocina"));

		ParteEntity updatedParte = parteRepository.findDetailedById(parteId).orElseThrow();
		assertThat(updatedParte.getRespuestasEspecificas()).hasSize(6);
		assertThat(updatedParte.getRespuestasEspecificas())
			.extracting(respuesta -> respuesta.getCodigoCampo() + "=" + respuesta.getValor())
			.contains("origenAgua=tuberia_privada", "zonaAfectada=cocina");
	}

	@Test
	void shouldStoreThreeImagesAndRejectInvalidFormats() throws Exception {
		Long parteId = createPart();

		mockMvc.perform(multipart("/api/partes/{id}/evidencias", parteId)
				.file(new MockMultipartFile("archivo", "general.jpg", "image/jpeg", "jpg".getBytes()))
				.param("codigoVista", "vista_general_estancia"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.codigoVista").value("vista_general_estancia"));

		mockMvc.perform(multipart("/api/partes/{id}/evidencias", parteId)
				.file(new MockMultipartFile("archivo", "origen.png", "image/png", "png".getBytes()))
				.param("codigoVista", "origen_agua"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.codigoVista").value("origen_agua"));

		mockMvc.perform(multipart("/api/partes/{id}/evidencias", parteId)
				.file(new MockMultipartFile("archivo", "objetos.jpg", "image/jpeg", "jpg".getBytes()))
				.param("codigoVista", "objetos_zona_afectada"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.codigoVista").value("objetos_zona_afectada"));

		mockMvc.perform(get("/api/partes/{id}", parteId))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.estadoWizard").value("PASO_3_COMPLETADO"))
			.andExpect(jsonPath("$.estadoResolucion").value("ENVIADO"))
			.andExpect(jsonPath("$.evidencias.length()").value(3));

		Long invalidPartId = createPart();
		mockMvc.perform(multipart("/api/partes/{id}/evidencias", invalidPartId)
				.file(new MockMultipartFile("archivo", "nota.txt", "text/plain", "txt".getBytes()))
				.param("codigoVista", "vista_general_estancia"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fieldErrors.vista_general_estancia").value("Solo se permiten imagenes JPG o PNG."));
	}

	@Test
	void shouldReturnStoredEvidenceBinaryForIncidentStateGallery() throws Exception {
		Long parteId = createPart();

		mockMvc.perform(multipart("/api/partes/{id}/evidencias", parteId)
				.file(new MockMultipartFile("archivo", "general.jpg", "image/jpeg", "jpg".getBytes()))
				.param("codigoVista", "vista_general_estancia"))
			.andExpect(status().isOk());

		mockMvc.perform(get("/api/partes/{id}/evidencias/{codigoVista}/archivo", parteId, "vista_general_estancia"))
			.andExpect(status().isOk())
			.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().contentType("image/jpeg"))
			.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header().string("Content-Disposition", org.hamcrest.Matchers.containsString("general.jpg")))
			.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().bytes("jpg".getBytes()));
	}

	@Test
	void shouldListAllPartsOrderedByNewestAndExposeResolutionState() throws Exception {
		Long firstId = createPart();
		Long secondId = createPart();

		mockMvc.perform(get("/api/partes"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(2))
			.andExpect(jsonPath("$[0].id").value(secondId))
			.andExpect(jsonPath("$[0].referencia").value(org.hamcrest.Matchers.matchesPattern("INC-\\d{6}")))
			.andExpect(jsonPath("$[0].estadoResolucion").value("PENDIENTE_VALIDACION"))
			.andExpect(jsonPath("$[1].id").value(firstId));
	}

	@Test
	void shouldReturnResolutionStatsForDashboard() throws Exception {
		Long firstId = createPart();
		Long secondId = createPart();

		completePart(firstId);

		mockMvc.perform(get("/api/partes/estadisticas"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.total").value(2))
			.andExpect(jsonPath("$.activos").value(2))
			.andExpect(jsonPath("$.resueltos").value(0))
			.andExpect(jsonPath("$.enEspera").value(1))
			.andExpect(jsonPath("$.resolutionCounts[0].code").value("ENVIADO"))
			.andExpect(jsonPath("$.resolutionCounts[0].count").value(1))
			.andExpect(jsonPath("$.resolutionCounts[2].code").value("PENDIENTE_VALIDACION"))
			.andExpect(jsonPath("$.resolutionCounts[2].count").value(1));
	}

	@Test
	void shouldKeepResolutionStateWhenUpdatingCompletedPartWithoutBreakingIt() throws Exception {
		Long parteId = createPart();
		completePart(parteId);

		mockMvc.perform(put("/api/partes/{id}", parteId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{
					  "tipoIncidente": "INUNDACION_FUGA_AGUA",
					  "fechaSuceso": "2026-04-14",
					  "horaSuceso": "09:30:00",
					  "direccion": "Calle Reformada 15",
					  "descripcion": "Revision tras completar fotos",
					  "elementoDanado": "Parquet",
					  "nombreContacto": "Ana Perez",
					  "telefonoContacto": "+34600000000",
					  "observaciones": "Actualizacion",
					  "specificAnswers": {
					    "origenAgua": "tuberia_privada",
					    "zonaAfectada": "cocina",
					    "tiempoEstimadoFuga": "30 minutos",
					    "elementosDanadosEspecificos": "Armario inferior",
					    "sigueSaliendoAgua": "false",
					    "suministroCortado": "true"
					  }
					}
					"""))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.estadoWizard").value("PASO_3_COMPLETADO"))
			.andExpect(jsonPath("$.estadoResolucion").value("ENVIADO"));
	}

	@Test
	void shouldReturnNotFoundWhenPartDoesNotExist() throws Exception {
		mockMvc.perform(get("/api/partes/{id}", 999999L))
			.andExpect(status().isNotFound());
	}

	@Test
	void shouldDeriveIncidentSummaryForEveryIncidentType() throws Exception {
		Long cristalId = createPart("""
			{
			  "tipoIncidente": "ROTURA_CRISTAL_VENTANA",
			  "fechaSuceso": "2026-04-12",
			  "horaSuceso": "10:15:00",
			  "direccion": "Calle Cristal 10",
			  "descripcion": "Cristal roto en la terraza",
			  "elementoDanado": "Ventanal",
			  "nombreContacto": "Ana Perez",
			  "telefonoContacto": "+34600000000",
			  "observaciones": "",
			  "specificAnswers": {
			    "tipoCristal": "templado",
			    "ubicacion": "balcon",
			    "tamanoAproximado": "120x80 cm",
			    "totalmenteRoto": "true",
			    "riesgoCaidaOCortes": "false"
			  }
			}
			""");
		mockMvc.perform(get("/api/partes/{id}", cristalId))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.ubicacionEnPropiedad").value("balcon"))
			.andExpect(jsonPath("$.gravedadEstimada.code").value("MEDIA"))
			.andExpect(jsonPath("$.nivelUrgencia.code").value("PRIORITARIA"));

		Long banoId = createPart("""
			{
			  "tipoIncidente": "AVERIA_BANO",
			  "fechaSuceso": "2026-04-12",
			  "horaSuceso": "11:00:00",
			  "direccion": "Calle Bano 11",
			  "descripcion": "El WC no funciona bien",
			  "elementoDanado": "WC",
			  "nombreContacto": "Ana Perez",
			  "telefonoContacto": "+34600000000",
			  "observaciones": "",
			  "specificAnswers": {
			    "tipoSanitario": "wc",
			    "tipoProblema": "rotura",
			    "aguaSigueCorriendo": "false",
			    "sePuedeUsarSanitario": "false",
			    "nivelUrgencia": "alto",
			    "zonaAfectada": "bano principal"
			  }
			}
			""");
		mockMvc.perform(get("/api/partes/{id}", banoId))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.ubicacionEnPropiedad").value("bano principal"))
			.andExpect(jsonPath("$.gravedadEstimada.code").value("ALTA"))
			.andExpect(jsonPath("$.nivelUrgencia.code").value("INMEDIATA"));

		Long mamparaId = createPart("""
			{
			  "tipoIncidente": "ROTURA_MAMPARA",
			  "fechaSuceso": "2026-04-12",
			  "horaSuceso": "12:00:00",
			  "direccion": "Calle Mampara 12",
			  "descripcion": "La mampara no deja usar la ducha",
			  "elementoDanado": "Mampara",
			  "nombreContacto": "Ana Perez",
			  "telefonoContacto": "+34600000000",
			  "observaciones": "",
			  "specificAnswers": {
			    "tipoMampara": "corredera",
			    "material": "cristal templado",
			    "puertaSigueFuncionando": "true",
			    "cristalTempladoFragmentado": "false",
			    "impideUsarDuchaOBano": "true"
			  }
			}
			""");
		mockMvc.perform(get("/api/partes/{id}", mamparaId))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.ubicacionEnPropiedad").value("Zona de ducha o bano"))
			.andExpect(jsonPath("$.gravedadEstimada.code").value("ALTA"))
			.andExpect(jsonPath("$.nivelUrgencia.code").value("PRIORITARIA"));

		Long vitroId = createPart("""
			{
			  "tipoIncidente": "ROTURA_VITROCERAMICA",
			  "fechaSuceso": "2026-04-12",
			  "horaSuceso": "13:00:00",
			  "direccion": "Calle Cocina 13",
			  "descripcion": "La vitro esta rota",
			  "elementoDanado": "Vitroceramica",
			  "nombreContacto": "Ana Perez",
			  "telefonoContacto": "+34600000000",
			  "observaciones": "",
			  "specificAnswers": {
			    "marcaModelo": "Bosch Serie 4",
			    "fuegosAfectados": "3",
			    "tipoDano": "rotura",
			    "funcionaParcialmente": "false",
			    "producidoPor": "golpe"
			  }
			}
			""");
		mockMvc.perform(get("/api/partes/{id}", vitroId))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.ubicacionEnPropiedad").value("Cocina"))
			.andExpect(jsonPath("$.gravedadEstimada.code").value("ALTA"))
			.andExpect(jsonPath("$.nivelUrgencia.code").value("INMEDIATA"));

		Long inundacionId = createPart();
		mockMvc.perform(get("/api/partes/{id}", inundacionId))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.ubicacionEnPropiedad").value("salon"))
			.andExpect(jsonPath("$.gravedadEstimada.code").value("ALTA"))
			.andExpect(jsonPath("$.nivelUrgencia.code").value("INMEDIATA"));

		Long incendioId = createPart("""
			{
			  "tipoIncidente": "INCENDIO_HUMO_FUEGO",
			  "fechaSuceso": "2026-04-12",
			  "horaSuceso": "14:00:00",
			  "direccion": "Calle Fuego 14",
			  "descripcion": "Hubo fuego en la cocina",
			  "elementoDanado": "Campana",
			  "nombreContacto": "Ana Perez",
			  "telefonoContacto": "+34600000000",
			  "observaciones": "",
			  "specificAnswers": {
			    "zonaOrigen": "cocina",
			    "elementoProvocoIncidente": "campana extractora",
			    "danosVisibles": "Muebles y pared afectados",
			    "mobiliarioElectrodomesticosAfectados": "true",
			    "tipoIncendio": "humo_y_fuego",
			    "intervinieronBomberos": "true"
			  }
			}
			""");
		mockMvc.perform(get("/api/partes/{id}", incendioId))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.ubicacionEnPropiedad").value("cocina"))
			.andExpect(jsonPath("$.gravedadEstimada.code").value("ALTA"))
			.andExpect(jsonPath("$.nivelUrgencia.code").value("INMEDIATA"));
	}

	private Long createPart() throws Exception {
		return createPart("""
			{
			  "tipoIncidente": "INUNDACION_FUGA_AGUA",
			  "fechaSuceso": "2026-04-12",
			  "horaSuceso": "10:15:00",
			  "direccion": "Calle Mayor 12",
			  "descripcion": "Se ha inundado el salon",
			  "elementoDanado": "Suelo y mueble",
			  "nombreContacto": "Ana Perez",
			  "telefonoContacto": "+34600000000",
			  "observaciones": "Observaciones",
			  "specificAnswers": {
			    "origenAgua": "red_general",
			    "zonaAfectada": "salon",
			    "tiempoEstimadoFuga": "2 horas",
			    "elementosDanadosEspecificos": "Sofa y parquet",
			    "sigueSaliendoAgua": "true",
			    "suministroCortado": "false"
			  }
			}
			""");
	}

	private Long createPart(String json) throws Exception {
		String response = mockMvc.perform(post("/api/partes")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();

		String idValue = response.replaceAll(".*\"id\":(\\d+).*", "$1");
		return Long.parseLong(idValue);
	}

	private void completePart(Long parteId) throws Exception {
		mockMvc.perform(multipart("/api/partes/{id}/evidencias", parteId)
				.file(new MockMultipartFile("archivo", "general.jpg", "image/jpeg", "jpg".getBytes()))
				.param("codigoVista", "vista_general_estancia"))
			.andExpect(status().isOk());

		mockMvc.perform(multipart("/api/partes/{id}/evidencias", parteId)
				.file(new MockMultipartFile("archivo", "origen.png", "image/png", "png".getBytes()))
				.param("codigoVista", "origen_agua"))
			.andExpect(status().isOk());

		mockMvc.perform(multipart("/api/partes/{id}/evidencias", parteId)
				.file(new MockMultipartFile("archivo", "objetos.jpg", "image/jpeg", "jpg".getBytes()))
				.param("codigoVista", "objetos_zona_afectada"))
			.andExpect(status().isOk());
	}
}

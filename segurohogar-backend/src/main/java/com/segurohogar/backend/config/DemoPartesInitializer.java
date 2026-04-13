package com.segurohogar.backend.config;

import com.segurohogar.backend.models.EstadoResolucionParte;
import com.segurohogar.backend.models.EstadoWizard;
import com.segurohogar.backend.models.ParteEntity;
import com.segurohogar.backend.models.RespuestaEspecificaEntity;
import com.segurohogar.backend.models.TipoIncidente;
import com.segurohogar.backend.repository.ParteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

@Component
public class DemoPartesInitializer implements CommandLineRunner {

	private final ParteRepository parteRepository;

	public DemoPartesInitializer(ParteRepository parteRepository) {
		this.parteRepository = parteRepository;
	}

	@Override
	public void run(String... args) {
		parteRepository.deleteAll();
		parteRepository.save(buildRoturaCristalEnviado());
		parteRepository.save(buildAveriaBanoPendienteValidacion());
		parteRepository.save(buildRoturaMamparaEnRevision());
		parteRepository.save(buildRoturaVitroResuelto());
		parteRepository.save(buildIncendioEnRevision());
	}

	private ParteEntity buildRoturaCristalEnviado() {
		return createParte(
			TipoIncidente.ROTURA_CRISTAL_VENTANA,
			EstadoResolucionParte.ENVIADO,
			LocalDate.now().minusDays(4),
			LocalTime.of(9, 30),
			"Avenida del Parque 14, Madrid",
			"Se ha roto el cristal de la puerta del balcon por un golpe fuerte de viento.",
			"Cristal de la puerta del balcon",
			"Lucia Martin",
			"+34611111111",
			"Hay restos de cristal apartados en una esquina.",
			Map.of(
				"tipoCristal", "templado",
				"ubicacion", "balcon",
				"tamanoAproximado", "100x80 cm",
				"totalmenteRoto", "true",
				"riesgoCaidaOCortes", "false"
			)
		);
	}

	private ParteEntity buildAveriaBanoPendienteValidacion() {
		return createParte(
			TipoIncidente.AVERIA_BANO,
			EstadoResolucionParte.PENDIENTE_VALIDACION,
			LocalDate.now().minusDays(3),
			LocalTime.of(11, 15),
			"Calle Mayor 22, Valencia",
			"El lavabo pierde agua por la parte inferior y moja el mueble.",
			"Lavabo del bano principal",
			"Carlos Vega",
			"+34622222222",
			"Se ha colocado un cubo provisional.",
			Map.of(
				"tipoSanitario", "lavabo",
				"tipoProblema", "fuga_agua",
				"aguaSigueCorriendo", "false",
				"sePuedeUsarSanitario", "true",
				"nivelUrgencia", "medio",
				"zonaAfectada", "bano principal"
			)
		);
	}

	private ParteEntity buildRoturaMamparaEnRevision() {
		return createParte(
			TipoIncidente.ROTURA_MAMPARA,
			EstadoResolucionParte.EN_REVISION,
			LocalDate.now().minusDays(2),
			LocalTime.of(8, 45),
			"Plaza del Puerto 8, Malaga",
			"La mampara corredera se ha salido de la guia y la puerta no cierra bien.",
			"Mampara de la ducha",
			"Marta Gil",
			"+34633333333",
			"Los herrajes hacen ruido al moverla.",
			Map.of(
				"tipoMampara", "corredera",
				"material", "cristal templado",
				"puertaSigueFuncionando", "false",
				"cristalTempladoFragmentado", "false",
				"impideUsarDuchaOBano", "true"
			)
		);
	}

	private ParteEntity buildRoturaVitroResuelto() {
		return createParte(
			TipoIncidente.ROTURA_VITROCERAMICA,
			EstadoResolucionParte.RESUELTO,
			LocalDate.now().minusDays(6),
			LocalTime.of(20, 10),
			"Paseo de la Estacion 19, Sevilla",
			"La vitroceramica presenta una grieta y dos fuegos no funcionan.",
			"Vitroceramica de la cocina",
			"Javier Santos",
			"+34644444444",
			"El tecnico ya ha revisado el aparato.",
			Map.of(
				"marcaModelo", "Bosch Serie 4",
				"fuegosAfectados", "2",
				"tipoDano", "no_funciona",
				"funcionaParcialmente", "false",
				"producidoPor", "uso"
			)
		);
	}

	private ParteEntity buildIncendioEnRevision() {
		return createParte(
			TipoIncidente.INCENDIO_HUMO_FUEGO,
			EstadoResolucionParte.EN_REVISION,
			LocalDate.now().minusDays(1),
			LocalTime.of(18, 5),
			"Camino Real 5, Zaragoza",
			"Hubo un conato en la cocina con humo y danos en la campana extractora.",
			"Campana extractora y mueble alto",
			"Paula Moreno",
			"+34655555555",
			"Se ventilo la estancia tras la intervencion.",
			Map.of(
				"zonaOrigen", "cocina",
				"elementoProvocoIncidente", "campana extractora",
				"danosVisibles", "Hollin en pared y mueble superior",
				"mobiliarioElectrodomesticosAfectados", "true",
				"tipoIncendio", "humo_y_fuego",
				"intervinieronBomberos", "true"
			)
		);
	}

	private ParteEntity createParte(
		TipoIncidente tipoIncidente,
		EstadoResolucionParte estadoResolucion,
		LocalDate fechaSuceso,
		LocalTime horaSuceso,
		String direccion,
		String descripcion,
		String elementoDanado,
		String nombreContacto,
		String telefonoContacto,
		String observaciones,
		Map<String, String> specificAnswers
	) {
		ParteEntity parte = new ParteEntity();
		parte.setTipoIncidente(tipoIncidente);
		parte.setFechaSuceso(fechaSuceso);
		parte.setHoraSuceso(horaSuceso);
		parte.setDireccion(direccion);
		parte.setDescripcion(descripcion);
		parte.setElementoDanado(elementoDanado);
		parte.setNombreContacto(nombreContacto);
		parte.setTelefonoContacto(telefonoContacto);
		parte.setObservaciones(observaciones);
		parte.setEstadoWizard(EstadoWizard.PASO_2_COMPLETADO);
		parte.setEstadoResolucion(estadoResolucion);

		specificAnswers.forEach((codigoCampo, valor) -> {
			RespuestaEspecificaEntity respuesta = new RespuestaEspecificaEntity();
			respuesta.setCodigoCampo(codigoCampo);
			respuesta.setValor(valor);
			parte.addRespuestaEspecifica(respuesta);
		});

		return parte;
	}
}

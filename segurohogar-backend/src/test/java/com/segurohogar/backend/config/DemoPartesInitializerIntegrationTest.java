package com.segurohogar.backend.config;

import com.segurohogar.backend.repository.ParteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DemoPartesInitializerIntegrationTest {

	@Autowired
	private ParteRepository parteRepository;

	@Test
	void shouldInitializeFiveDemoPartsWithoutEvidenceOnStartup() {
		assertThat(parteRepository.count()).isEqualTo(5);
		assertThat(parteRepository.findAllByOrderByIdDesc())
			.allSatisfy(parte -> {
				assertThat(parte.getRespuestasEspecificas()).isNotEmpty();
				assertThat(parte.getEvidencias()).isEmpty();
			});
	}
}

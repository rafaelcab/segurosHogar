package com.segurohogar.backend.repository;

import com.segurohogar.backend.models.ParteEntity;
import com.segurohogar.backend.models.EstadoResolucionParte;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParteRepository extends JpaRepository<ParteEntity, Long> {

	@EntityGraph(attributePaths = {"respuestasEspecificas", "evidencias"})
	Optional<ParteEntity> findDetailedById(Long id);

	@EntityGraph(attributePaths = {"respuestasEspecificas", "evidencias"})
	List<ParteEntity> findAllByOrderByIdDesc();

	long countByEstadoResolucion(EstadoResolucionParte estadoResolucion);
}

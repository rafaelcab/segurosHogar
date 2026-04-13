package com.segurohogar.backend.repository;

import com.segurohogar.backend.models.EvidenciaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EvidenciaRepository extends JpaRepository<EvidenciaEntity, Long> {

	Optional<EvidenciaEntity> findByParteIdAndCodigoVista(Long parteId, String codigoVista);
}

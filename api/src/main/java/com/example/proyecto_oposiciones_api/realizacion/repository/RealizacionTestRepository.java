package com.example.proyecto_oposiciones_api.realizacion.repository;

import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.domain.RealizacionTest;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RealizacionTestRepository extends JpaRepository<RealizacionTest, Long> {

    Optional<RealizacionTest> findByUsuarioIdAndTestIdAndEstado(
            Long usuarioId, Long testId, EstadoRealizacion estado);

    boolean existsByTestId(Long testId);
}
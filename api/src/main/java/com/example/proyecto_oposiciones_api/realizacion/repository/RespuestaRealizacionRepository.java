package com.example.proyecto_oposiciones_api.realizacion.repository;

import com.example.proyecto_oposiciones_api.realizacion.domain.RespuestaRealizacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RespuestaRealizacionRepository extends JpaRepository<RespuestaRealizacion, Long> {
    boolean existsByPreguntaId(Long preguntaId);

    boolean existsByRespuestaId(Long respuestaId);
}

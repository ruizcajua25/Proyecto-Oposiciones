package com.example.proyecto_oposiciones_api.realizacion.repository;

import com.example.proyecto_oposiciones_api.realizacion.domain.RespuestaRealizacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RespuestaRealizacionRepository extends JpaRepository<RespuestaRealizacion, Long> {
    boolean existsByPreguntaId(Long preguntaId);

    @Query("select count(rr) > 0 from RespuestaRealizacion rr join rr.respuestasSeleccionadas s where s.id = :respuestaId")
    boolean existsByRespuestaId(@Param("respuestaId") Long respuestaId);
}

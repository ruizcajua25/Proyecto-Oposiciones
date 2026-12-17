package com.example.proyecto_oposiciones_api.realizacion.repository;

import com.example.proyecto_oposiciones_api.realizacion.domain.RespuestaRealizacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RespuestaRealizacionRepository extends JpaRepository<RespuestaRealizacion, Long> {
    boolean existsByPreguntaId(Long preguntaId);

    /** RN-06: true si algún usuario marcó esta respuesta (tabla respuesta_seleccionada). */
    @Query("select count(rr) > 0 from RespuestaRealizacion rr "
            + "join rr.respuestasSeleccionadas r where r.id = :respuestaId")
    boolean existsByRespuestaId(Long respuestaId);
}

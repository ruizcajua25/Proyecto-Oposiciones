package com.example.proyecto_oposiciones_api.pregunta.repository;

import com.example.proyecto_oposiciones_api.pregunta.domain.Respuesta;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RespuestaRepository extends JpaRepository<Respuesta, Long> {

    /** Respuestas de varias preguntas en una sola consulta, en su orden de presentación. */
    @Query("select r from Respuesta r where r.pregunta.id in :preguntaIds order by r.orden")
    List<Respuesta> findByPreguntaIds(Collection<Long> preguntaIds);
}

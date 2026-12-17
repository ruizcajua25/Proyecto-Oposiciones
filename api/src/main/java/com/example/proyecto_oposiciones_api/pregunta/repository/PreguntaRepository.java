package com.example.proyecto_oposiciones_api.pregunta.repository;

import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    @EntityGraph(attributePaths = {"respuestas"})
    Optional<Pregunta> findWithDetalleById(Long id);

    /** Sin grafo a propósito: paginar junto a una colección obliga a Hibernate a paginar en memoria. */
    Page<Pregunta> findByEnunciadoContainingIgnoreCase(String texto, Pageable pageable);

    /** Segunda consulta del listado: carga de una vez las respuestas de la página (sin N+1). */
    @EntityGraph(attributePaths = {"respuestas"})
    List<Pregunta> findByIdIn(Collection<Long> ids);
}

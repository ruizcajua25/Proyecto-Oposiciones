package com.example.proyecto_oposiciones_api.pregunta.repository;

import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.Optional;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    @EntityGraph(attributePaths = {"respuestas"})
    Optional<Pregunta> findWithDetalleById(Long id);

    @EntityGraph(attributePaths = {"respuestas"})
    Page<Pregunta> findAll(Pageable pageable);
}

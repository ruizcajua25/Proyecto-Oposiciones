package com.example.proyecto_oposiciones_api.test.repository;

import com.example.proyecto_oposiciones_api.test.domain.Test;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** Consultas de la composición de un test (T-19), separadas de TestRepository (T-17). */
public interface TestComposicionRepository extends JpaRepository<Test, Long> {

  /** Carga el test, sus TestPregunta y cada Pregunta en una sola consulta (sin N+1). */
  @EntityGraph(attributePaths = {"preguntas", "preguntas.pregunta"})
  Optional<Test> findConComposicionById(Long id);
}

package com.example.proyecto_oposiciones_api.test.repository;

import com.example.proyecto_oposiciones_api.test.domain.TestPregunta;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestPreguntaRepository extends JpaRepository<TestPregunta, Long> {

  /** Para comprobar RN-07 (una pregunta no se repite dentro de un test) y RN-06 (borrado). */
  boolean existsByTestIdAndPreguntaId(Long testId, Long preguntaId);

  boolean existsByPreguntaId(Long preguntaId);

  /** Preguntas de un test con su puntuación, en el orden del test. */
  List<TestPregunta> findByTestIdOrderByOrdenAsc(Long testId);

  /** Igual que la anterior pero con la pregunta cargada en la misma consulta (sin N+1). */
  @EntityGraph(attributePaths = "pregunta")
  List<TestPregunta> findConPreguntaByTestIdOrderByOrdenAsc(Long testId);
}

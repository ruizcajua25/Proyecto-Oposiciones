package com.example.proyecto_oposiciones_api.test.repository;

import com.example.proyecto_oposiciones_api.test.domain.TestPregunta;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TestPreguntaRepository extends JpaRepository<TestPregunta, Long> {

  /** Para comprobar RN-07 (una pregunta no se repite dentro de un test) y RN-06 (borrado). */
  boolean existsByTestIdAndPreguntaId(Long testId, Long preguntaId);

  boolean existsByPreguntaId(Long preguntaId);

  /** Preguntas de un test con su puntuación, en el orden del test. */
  List<TestPregunta> findByTestIdOrderByOrdenAsc(Long testId);

  /** Igual que la anterior pero con la pregunta cargada en la misma consulta (sin N+1). */
  @EntityGraph(attributePaths = "pregunta")
  List<TestPregunta> findConPreguntaByTestIdOrderByOrdenAsc(Long testId);

  /** Tests de cada pregunta, en una sola consulta (las que no están en ninguno no aparecen). */
  @Query(
      "select tp.pregunta.id as preguntaId, tp.test.id as testId, tp.test.nombre as nombre"
          + " from TestPregunta tp where tp.pregunta.id in :ids order by tp.test.nombre")
  List<TestDePregunta> findTestsPorPreguntaIds(Collection<Long> ids);

  interface TestDePregunta {
    Long getPreguntaId();

    Long getTestId();

    String getNombre();
  }
}

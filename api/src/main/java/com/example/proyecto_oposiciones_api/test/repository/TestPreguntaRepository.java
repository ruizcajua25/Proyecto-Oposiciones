package com.example.proyecto_oposiciones_api.test.repository;

import com.example.proyecto_oposiciones_api.test.domain.TestPregunta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestPreguntaRepository extends JpaRepository<TestPregunta, Long> {

  /** Para comprobar RN-07 (una pregunta no se repite dentro de un test) y RN-06 (borrado). */
  boolean existsByTestIdAndPreguntaId(Long testId, Long preguntaId);

  boolean existsByPreguntaId(Long preguntaId);
}

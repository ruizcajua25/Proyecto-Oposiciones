package com.example.proyecto_oposiciones_api.test.dto;

import com.example.proyecto_oposiciones_api.test.domain.Test;
import com.example.proyecto_oposiciones_api.test.domain.TestPregunta;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

public record TestComposicionResponse(
    Long testId,
    String nombreTest,
    boolean bloqueado,
    BigDecimal puntuacionTotal,
    List<PreguntaComposicionResponse> preguntas) {

  /** Debe llamarse dentro de la transacción y con las preguntas ya cargadas. */
  public static TestComposicionResponse from(Test test, boolean bloqueado) {
    return new TestComposicionResponse(
        test.getId(),
        test.getNombre(),
        bloqueado,
        test.calcularPuntuacionMaxima(),
        test.getPreguntas().stream()
            .sorted(Comparator.comparingInt(TestPregunta::getOrden))
            .map(PreguntaComposicionResponse::from)
            .toList());
  }
}

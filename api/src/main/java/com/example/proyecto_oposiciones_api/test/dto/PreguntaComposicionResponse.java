package com.example.proyecto_oposiciones_api.test.dto;

import com.example.proyecto_oposiciones_api.test.domain.TestPregunta;
import java.math.BigDecimal;

public record PreguntaComposicionResponse(
    Long preguntaId, String enunciado, BigDecimal puntuacion, int orden) {

  public static PreguntaComposicionResponse from(TestPregunta testPregunta) {
    return new PreguntaComposicionResponse(
        testPregunta.getPregunta().getId(),
        testPregunta.getPregunta().getEnunciado(),
        testPregunta.getPuntuacion(),
        testPregunta.getOrden());
  }
}

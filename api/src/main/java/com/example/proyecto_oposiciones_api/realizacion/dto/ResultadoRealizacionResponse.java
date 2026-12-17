package com.example.proyecto_oposiciones_api.realizacion.dto;

import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Resultado de una realización finalizada. Aquí sí se revelan las respuestas correctas (RN-11). */
public record ResultadoRealizacionResponse(
    Long id,
    Long testId,
    EstadoRealizacion estado,
    Instant fechaInicio,
    Instant fechaFin,
    BigDecimal puntuacionObtenida,
    BigDecimal puntuacionMaxima,
    List<ResultadoPregunta> preguntas) {

  public record ResultadoPregunta(
      Long preguntaId,
      String enunciado,
      boolean correcta,
      BigDecimal puntuacionObtenida,
      BigDecimal puntuacionMaxima,
      List<Long> respuestasSeleccionadas,
      List<Long> respuestasCorrectas) {}
}

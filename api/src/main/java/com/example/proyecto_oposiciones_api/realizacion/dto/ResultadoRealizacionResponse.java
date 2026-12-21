package com.example.proyecto_oposiciones_api.realizacion.dto;

import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.domain.ModoRealizacion;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Resultado de una realización finalizada. Aquí sí se revelan las respuestas correctas (RN-11). */
public record ResultadoRealizacionResponse(
    Long id,
    Long testId,
    EstadoRealizacion estado,
    ModoRealizacion modo,
    Integer tiempoUtilizadoSegundos,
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
      List<Long> respuestasCorrectas,
      List<Opcion> opciones) {}

  /** Opción de una pregunta con lo que marcó el usuario y si era correcta. */
  public record Opcion(Long id, String texto, boolean seleccionada, boolean correcta) {}
}

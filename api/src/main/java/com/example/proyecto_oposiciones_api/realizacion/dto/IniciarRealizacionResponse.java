package com.example.proyecto_oposiciones_api.realizacion.dto;

import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.domain.ModoRealizacion;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Realización recién iniciada (o reutilizada) con las preguntas del test. Por RN-11 NO incluye qué
 * respuestas son correctas: eso solo se conoce al finalizar.
 */
public record IniciarRealizacionResponse(
        Long id,
        Long testId,
        String testNombre,
        String testDescripcion,
        EstadoRealizacion estado,
        ModoRealizacion modo,
        Integer tiempoLimiteSegundos,
        Instant fechaInicio,
        BigDecimal puntuacionMaxima,
        List<PreguntaRealizacion> preguntas) {

  /** Pregunta en el orden del test, con la puntuación que vale dentro de él. */
  public record PreguntaRealizacion(
          Long id,
          String enunciado,
          int orden,
          BigDecimal puntuacion,
          List<OpcionRealizacion> opciones,
          boolean multiple) {}

  /** Opción de respuesta: solo identificador, texto y orden de presentación. */
  public record OpcionRealizacion(Long id, String texto, int orden) {}
}

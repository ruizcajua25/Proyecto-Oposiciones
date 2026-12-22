package com.example.proyecto_oposiciones_api.realizacion.dto;

import java.util.List;

/** Preguntas falladas para repasar; nunca revela la respuesta correcta antes de responder. */
public record RepasoRealizacionResponse(Long realizacionId, Long testId, String testNombre,
    List<PreguntaRepaso> preguntas) {
  public record PreguntaRepaso(Long id, String enunciado, boolean multiple, List<OpcionRepaso> respuestas) {}
  public record OpcionRepaso(Long id, String texto, int orden) {}
}

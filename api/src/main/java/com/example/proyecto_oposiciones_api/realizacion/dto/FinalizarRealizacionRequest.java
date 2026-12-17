package com.example.proyecto_oposiciones_api.realizacion.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/** Respuestas enviadas al finalizar. Las preguntas que no aparezcan se consideran sin responder. */
public record FinalizarRealizacionRequest(@NotNull List<@NotNull @Valid RespuestaPreguntaRequest> respuestas) {

  /** Respuestas marcadas para una pregunta; una lista vacía o nula equivale a dejarla en blanco. */
  public record RespuestaPreguntaRequest(@NotNull Long preguntaId, List<@NotNull Long> respuestaIds) {}
}

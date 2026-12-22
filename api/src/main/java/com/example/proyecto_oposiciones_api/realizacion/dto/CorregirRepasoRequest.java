package com.example.proyecto_oposiciones_api.realizacion.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/** Respuestas de un repaso efímero. */
public record CorregirRepasoRequest(@NotNull List<@NotNull @Valid RespuestaRepaso> respuestas) {
  public record RespuestaRepaso(@NotNull Long preguntaId, List<@NotNull Long> respuestaIds) {}
}

package com.example.proyecto_oposiciones_api.realizacion.dto;

import java.util.List;

/** Corrección del repaso, calculada en memoria y no persistida. */
public record ResultadoRepasoResponse(int aciertos, int fallos, List<PreguntaCorregida> preguntas) {
  public record PreguntaCorregida(Long preguntaId, String enunciado, boolean correcta,
      List<Long> respuestasSeleccionadas, List<OpcionCorregida> opciones) {}
  public record OpcionCorregida(Long id, String texto, boolean seleccionada, boolean correcta) {}
}

package com.example.proyecto_oposiciones_api.estadistica.dto;

import java.time.Instant;
import java.util.List;

/**
 * Estadísticas del usuario autenticado (solo realizaciones FINALIZADA). Los porcentajes van de 0 a
 * 100 con un decimal y son null cuando no hay preguntas que calcular (estado vacío).
 */
public record EstadisticasResponse(
    Resumen resumen,
    UltimoIntento ultimoIntento,
    List<IntentoResponse> evolucion,
    List<GrupoResponse> porEtiqueta,
    List<GrupoResponse> porTest) {

  /** Indicadores generales. {@code sinResponder} y {@code incorrectas} suman las preguntas no acertadas. */
  public record Resumen(
      long intentosCompletados,
      long preguntasTotales,
      long aciertos,
      long incorrectas,
      long sinResponder,
      Double porcentajeAciertos) {}

  public record UltimoIntento(
      Long realizacionId, String testNombre, Instant fecha, long aciertos, long preguntas, Double porcentaje) {}

  /** Un punto de la evolución (orden cronológico, de más antiguo a más reciente). */
  public record IntentoResponse(
      Long realizacionId, String testNombre, Instant fecha, long aciertos, long preguntas, Double porcentaje) {}

  /** Media de aciertos de una etiqueta o de un test. */
  public record GrupoResponse(
      Long id, String nombre, long realizaciones, long aciertos, long preguntas, Double porcentajeAciertos) {}
}

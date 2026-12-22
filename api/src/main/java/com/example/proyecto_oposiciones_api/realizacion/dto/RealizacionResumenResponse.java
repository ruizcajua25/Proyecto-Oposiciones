package com.example.proyecto_oposiciones_api.realizacion.dto;

import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.domain.ModoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.domain.RealizacionTest;
import java.math.BigDecimal;
import java.time.Instant;

/** Fila del historial del usuario. Las puntuaciones son nulas mientras está en curso. */
public record RealizacionResumenResponse(
        Long id,
        Long testId,
        String testNombre,
        EstadoRealizacion estado,
        Instant fechaInicio,
        Instant fechaFin,
        BigDecimal puntuacionObtenida,
        BigDecimal puntuacionMaxima,
        ModoRealizacion modo,
        Integer tiempoUtilizadoSegundos) {

  public static RealizacionResumenResponse de(RealizacionTest r) {
    return new RealizacionResumenResponse(
        r.getId(),
        r.getTest().getId(),
        r.getTest().getNombre(),
        r.getEstado(),
        r.getFechaInicio(),
        r.getFechaFin(),
        r.getPuntuacionObtenida(),
        r.getPuntuacionMaxima(),
        r.getModo(),
        r.getTiempoUtilizadoSegundos());
  }
}

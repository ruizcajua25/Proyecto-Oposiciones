package com.example.proyecto_oposiciones_api.estadistica.service;

import com.example.proyecto_oposiciones_api.estadistica.dto.EstadisticasPorTestResponse;
import com.example.proyecto_oposiciones_api.estadistica.dto.EstadisticasResponse;
import com.example.proyecto_oposiciones_api.estadistica.dto.EstadisticasResponse.GrupoResponse;
import com.example.proyecto_oposiciones_api.estadistica.dto.EstadisticasResponse.IntentoResponse;
import com.example.proyecto_oposiciones_api.estadistica.dto.EstadisticasResponse.Resumen;
import com.example.proyecto_oposiciones_api.estadistica.dto.EstadisticasResponse.UltimoIntento;
import com.example.proyecto_oposiciones_api.estadistica.repository.EstadisticaRepository;
import com.example.proyecto_oposiciones_api.estadistica.repository.EstadisticaRepository.Grupo;
import com.example.proyecto_oposiciones_api.estadistica.repository.EstadisticaRepository.Intento;
import com.example.proyecto_oposiciones_api.estadistica.repository.EstadisticaRepository.Totales;
import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstadisticaService {

  /** Cuántos intentos recientes se devuelven en la evolución (el gráfico no necesita más). */
  static final int INTENTOS_EVOLUCION = 20;

  private final EstadisticaRepository repositorio;

  public EstadisticaService(EstadisticaRepository repositorio) {
    this.repositorio = repositorio;
  }

  @Transactional(readOnly = true)
  public EstadisticasResponse obtener(String username) {
    Totales totales = repositorio.totales(username, EstadoRealizacion.FINALIZADA);
    long sinResponder = repositorio.sinResponder(username, EstadoRealizacion.FINALIZADA);
    List<Intento> recientes =
        repositorio.ultimosIntentos(
            username, EstadoRealizacion.FINALIZADA, PageRequest.of(0, INTENTOS_EVOLUCION));

    Resumen resumen =
        new Resumen(
            totales.intentos(),
            totales.preguntas(),
            totales.aciertos(),
            totales.preguntas() - totales.aciertos() - sinResponder,
            sinResponder,
            porcentaje(totales.aciertos(), totales.preguntas()));

    UltimoIntento ultimo =
        recientes.isEmpty() ? null : aUltimo(recientes.get(0));

    // La consulta trae del más reciente al más antiguo; la evolución se dibuja en orden cronológico
    List<IntentoResponse> evolucion = new ArrayList<>();
    for (Intento i : recientes) {
      evolucion.add(
          new IntentoResponse(
              i.realizacionId(),
              i.testNombre(),
              i.fecha(),
              i.aciertos(),
              i.preguntas(),
              porcentaje(i.aciertos(), i.preguntas())));
    }
    Collections.reverse(evolucion);

    return new EstadisticasResponse(
        resumen,
        ultimo,
        evolucion,
        grupos(repositorio.porEtiqueta(username, EstadoRealizacion.FINALIZADA)),
        grupos(repositorio.porTest(username, EstadoRealizacion.FINALIZADA)));
  }

  private static UltimoIntento aUltimo(Intento i) {
    return new UltimoIntento(
        i.realizacionId(),
        i.testNombre(),
        i.fecha(),
        i.aciertos(),
        i.preguntas(),
        porcentaje(i.aciertos(), i.preguntas()));
  }

  private static List<GrupoResponse> grupos(List<Grupo> filas) {
    return filas.stream()
        .map(
            g ->
                new GrupoResponse(
                    g.id(),
                    g.nombre(),
                    g.realizaciones(),
                    g.aciertos(),
                    g.preguntas(),
                    porcentaje(g.aciertos(), g.preguntas())))
        .toList();
  }

  /** Porcentaje con un decimal; null si no hay preguntas. */
  static Double porcentaje(long aciertos, long preguntas) {
    if (preguntas == 0) {
      return null;
    }
    return Math.round(aciertos * 1000.0 / preguntas) / 10.0;
  }

  @Transactional(readOnly = true)
  public List<EstadisticasPorTestResponse> porTestDetallado(String username) {
    List<EstadisticaRepository.IntentoPorTest> filas =
            repositorio.intentosPorTest(username, EstadoRealizacion.FINALIZADA);

    Map<Long, List<EstadisticaRepository.IntentoPorTest>> porTest =
            filas.stream().collect(Collectors.groupingBy(EstadisticaRepository.IntentoPorTest::testId));

    List<EstadisticasPorTestResponse> resultado = new ArrayList<>();
    for (Map.Entry<Long, List<EstadisticaRepository.IntentoPorTest>> entry : porTest.entrySet()) {
      List<EstadisticaRepository.IntentoPorTest> intentos = entry.getValue(); // ordenados de más reciente a más antiguo
      long totalIntentos = intentos.size();

      List<Double> notas =
              intentos.stream()
                      .map(i -> notaSobre10(i.puntuacionObtenida(), i.puntuacionMaxima()))
                      .filter(Objects::nonNull)
                      .toList();

      Double notaMedia =
              notas.isEmpty()
                      ? null
                      : redondear2(notas.stream().mapToDouble(Double::doubleValue).average().orElse(0));
      Double mejorNota =
              notas.isEmpty()
                      ? null
                      : redondear2(notas.stream().mapToDouble(Double::doubleValue).max().orElse(0));

      Double ultimaNota =
              notaSobre10(intentos.get(0).puntuacionObtenida(), intentos.get(0).puntuacionMaxima());
      Double penultimaNota =
              intentos.size() > 1
                      ? notaSobre10(intentos.get(1).puntuacionObtenida(), intentos.get(1).puntuacionMaxima())
                      : null;
      Double tendencia =
              (ultimaNota != null && penultimaNota != null)
                      ? redondear2(ultimaNota - penultimaNota)
                      : null;

      long totalPreguntas = intentos.stream().mapToLong(EstadisticaRepository.IntentoPorTest::preguntas).sum();
      long totalAciertos = intentos.stream().mapToLong(EstadisticaRepository.IntentoPorTest::aciertos).sum();

      List<Long> duraciones =
              intentos.stream()
                      .filter(i -> i.fechaInicio() != null && i.fechaFin() != null)
                      .map(i -> Math.max(0, java.time.Duration.between(i.fechaInicio(), i.fechaFin()).getSeconds()))
                      .toList();
      Long tiempoMedioSegundos =
              duraciones.isEmpty()
                      ? null
                      : Math.round(duraciones.stream().mapToLong(Long::longValue).average().orElse(0));

      resultado.add(
              new EstadisticasPorTestResponse(
                      entry.getKey(),
                      totalIntentos,
                      notaMedia,
                      mejorNota,
                      ultimaNota,
                      intentos.get(0).fechaFin(),
                      tendencia,
                      tiempoMedioSegundos,
                      porcentaje(totalAciertos, totalPreguntas)));
    }
    return resultado;
  }

  private static Double notaSobre10(java.math.BigDecimal obtenida, java.math.BigDecimal maxima) {
    if (obtenida == null || maxima == null || maxima.compareTo(java.math.BigDecimal.ZERO) <= 0) {
      return null;
    }
    return redondear2(
            obtenida
                    .multiply(java.math.BigDecimal.TEN)
                    .divide(maxima, 4, java.math.RoundingMode.HALF_UP)
                    .doubleValue());
  }

  private static Double redondear2(double valor) {
    return Math.round(valor * 100.0) / 100.0;
  }
}

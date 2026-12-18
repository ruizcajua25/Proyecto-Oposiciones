package com.example.proyecto_oposiciones_api.estadistica.service;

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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
}

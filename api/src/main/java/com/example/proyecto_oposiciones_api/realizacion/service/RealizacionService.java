package com.example.proyecto_oposiciones_api.realizacion.service;

import com.example.proyecto_oposiciones_api.common.error.BusinessRuleException;
import com.example.proyecto_oposiciones_api.common.error.ConflictException;
import com.example.proyecto_oposiciones_api.common.error.NotFoundException;
import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.pregunta.domain.Respuesta;
import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.domain.RealizacionTest;
import com.example.proyecto_oposiciones_api.realizacion.domain.RespuestaRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.dto.FinalizarRealizacionRequest;
import com.example.proyecto_oposiciones_api.realizacion.dto.FinalizarRealizacionRequest.RespuestaPreguntaRequest;
import com.example.proyecto_oposiciones_api.pregunta.repository.RespuestaRepository;
import com.example.proyecto_oposiciones_api.realizacion.dto.RealizacionResumenResponse;
import com.example.proyecto_oposiciones_api.realizacion.dto.ResultadoRealizacionResponse;
import com.example.proyecto_oposiciones_api.realizacion.dto.ResultadoRealizacionResponse.Opcion;
import com.example.proyecto_oposiciones_api.realizacion.dto.ResultadoRealizacionResponse.ResultadoPregunta;
import com.example.proyecto_oposiciones_api.realizacion.repository.RealizacionTestRepository;
import com.example.proyecto_oposiciones_api.test.domain.TestPregunta;
import com.example.proyecto_oposiciones_api.test.repository.TestPreguntaRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RealizacionService {

  private final RealizacionTestRepository realizacionRepository;
  private final TestPreguntaRepository testPreguntaRepository;
  private final RespuestaRepository respuestaRepository;

  public RealizacionService(
      RealizacionTestRepository realizacionRepository,
      TestPreguntaRepository testPreguntaRepository,
      RespuestaRepository respuestaRepository) {
    this.realizacionRepository = realizacionRepository;
    this.testPreguntaRepository = testPreguntaRepository;
    this.respuestaRepository = respuestaRepository;
  }

  /** Historial del usuario autenticado, paginado. */
  @Transactional(readOnly = true)
  public Page<RealizacionResumenResponse> historial(String username, Pageable pageable) {
    return realizacionRepository
        .findByUsuarioUsernameIgnoreCase(username, pageable)
        .map(RealizacionResumenResponse::de);
  }

  /**
   * Resultado detallado de una realización propia ya finalizada (RN-11, RN-14). Si es de otro
   * usuario responde como si no existiera. Hace tres consultas, sin importar el número de preguntas.
   */
  @Transactional(readOnly = true)
  public ResultadoRealizacionResponse detalle(Long id, String username) {
    RealizacionTest realizacion =
        realizacionRepository
            .findDetalleByIdAndUsuarioUsernameIgnoreCase(id, username)
            .orElseThrow(() -> new NotFoundException("Realización", id));

    if (realizacion.getEstado() != EstadoRealizacion.FINALIZADA) {
      throw new ConflictException("La realización " + id + " todavía no está finalizada");
    }

    Map<Long, RespuestaRealizacion> porPregunta = new HashMap<>();
    for (RespuestaRealizacion rr : realizacion.getRespuestas()) {
      porPregunta.put(rr.getPregunta().getId(), rr);
    }

    Map<Long, List<Respuesta>> opcionesPorPregunta = new HashMap<>();
    if (!porPregunta.isEmpty()) {
      for (Respuesta r : respuestaRepository.findByPreguntaIds(porPregunta.keySet())) {
        opcionesPorPregunta.computeIfAbsent(r.getPregunta().getId(), k -> new ArrayList<>()).add(r);
      }
    }

    List<ResultadoPregunta> preguntas = new ArrayList<>();
    for (TestPregunta tp : testPreguntaRepository.findByTestIdOrderByOrdenAsc(realizacion.getTest().getId())) {
      RespuestaRealizacion rr = porPregunta.get(tp.getPregunta().getId());
      if (rr == null) {
        continue;
      }
      Set<Long> elegidas =
          rr.getRespuestasSeleccionadas().stream().map(Respuesta::getId).collect(Collectors.toSet());
      preguntas.add(
          resultadoPregunta(
              rr.getPregunta(),
              rr.isCorrecta(),
              rr.getPuntuacionObtenida(),
              tp.getPuntuacion(),
              elegidas,
              opcionesPorPregunta.getOrDefault(rr.getPregunta().getId(), List.of())));
    }

    return new ResultadoRealizacionResponse(
        realizacion.getId(),
        realizacion.getTest().getId(),
        realizacion.getEstado(),
        realizacion.getFechaInicio(),
        realizacion.getFechaFin(),
        realizacion.getPuntuacionObtenida(),
        realizacion.getPuntuacionMaxima(),
        preguntas);
  }

  /**
   * Corrige y finaliza una realización (RN-09, RN-12, RN-14). Crea una {@link RespuestaRealizacion}
   * por cada pregunta del test, también las no respondidas, y guarda las puntuaciones.
   */
  @Transactional
  public ResultadoRealizacionResponse finalizar(
      Long realizacionId, String username, FinalizarRealizacionRequest request) {
    RealizacionTest realizacion =
        realizacionRepository
            .findById(realizacionId)
            .filter(r -> r.getUsuario().getUsername().equalsIgnoreCase(username))
            // Para quien no es el dueño la realización "no existe" (RN-14)
            .orElseThrow(() -> new NotFoundException("Realización", realizacionId));

    if (realizacion.getEstado() == EstadoRealizacion.FINALIZADA) {
      throw new ConflictException("La realización " + realizacionId + " ya está finalizada");
    }

    List<TestPregunta> preguntasTest = realizacion.getTest().getPreguntas();
    Map<Long, Set<Long>> marcadas = agruparMarcadas(request, preguntasTest);

    BigDecimal total = BigDecimal.ZERO;
    BigDecimal maxima = BigDecimal.ZERO;
    List<ResultadoPregunta> resultado = new ArrayList<>();

    for (TestPregunta tp : preguntasTest) {
      Pregunta pregunta = tp.getPregunta();
      Set<Long> seleccionadas = marcadas.getOrDefault(pregunta.getId(), Set.of());
      Set<Long> correctas =
          pregunta.getRespuestas().stream()
              .filter(Respuesta::isCorrecta)
              .map(Respuesta::getId)
              .collect(Collectors.toSet());

      boolean acierta = esCorrecta(seleccionadas, correctas);
      BigDecimal puntos = acierta ? tp.getPuntuacion() : BigDecimal.ZERO;

      RespuestaRealizacion rr = realizacion.agregarRespuesta(pregunta, acierta, puntos);
      pregunta.getRespuestas().stream()
          .filter(r -> seleccionadas.contains(r.getId()))
          .forEach(rr::agregarRespuestaSeleccionada);

      total = total.add(puntos);
      maxima = maxima.add(tp.getPuntuacion());
      resultado.add(
          resultadoPregunta(
              pregunta, acierta, puntos, tp.getPuntuacion(), seleccionadas, pregunta.getRespuestas()));
    }

    realizacion.setPuntuacionObtenida(total);
    realizacion.setPuntuacionMaxima(maxima);
    realizacion.setFechaFin(Instant.now());
    realizacion.setEstado(EstadoRealizacion.FINALIZADA);
    realizacionRepository.saveAndFlush(realizacion);

    return new ResultadoRealizacionResponse(
        realizacion.getId(),
        realizacion.getTest().getId(),
        realizacion.getEstado(),
        realizacion.getFechaInicio(),
        realizacion.getFechaFin(),
        total,
        maxima,
        resultado);
  }

  private static ResultadoPregunta resultadoPregunta(
      Pregunta pregunta,
      boolean correcta,
      BigDecimal obtenida,
      BigDecimal maxima,
      Set<Long> seleccionadas,
      List<Respuesta> opciones) {
    return new ResultadoPregunta(
        pregunta.getId(),
        pregunta.getEnunciado(),
        correcta,
        obtenida,
        maxima,
        seleccionadas.stream().sorted().toList(),
        opciones.stream().filter(Respuesta::isCorrecta).map(Respuesta::getId).sorted().toList(),
        opciones.stream()
            .map(
                r ->
                    new Opcion(r.getId(), r.getTexto(), seleccionadas.contains(r.getId()), r.isCorrecta()))
            .toList());
  }

  /** RN-09: todo o nada; el conjunto marcado debe coincidir exactamente con el de correctas. */
  static boolean esCorrecta(Set<Long> seleccionadas, Set<Long> correctas) {
    return !correctas.isEmpty() && seleccionadas.equals(correctas);
  }

  /** Valida que preguntas y respuestas enviadas pertenezcan al test y agrupa por pregunta. */
  private Map<Long, Set<Long>> agruparMarcadas(
      FinalizarRealizacionRequest request, List<TestPregunta> preguntasTest) {
    Map<Long, Set<Long>> respuestasValidas = new HashMap<>();
    for (TestPregunta tp : preguntasTest) {
      respuestasValidas.put(
          tp.getPregunta().getId(),
          tp.getPregunta().getRespuestas().stream()
              .map(Respuesta::getId)
              .collect(Collectors.toSet()));
    }

    Map<Long, Set<Long>> marcadas = new HashMap<>();
    for (RespuestaPreguntaRequest item : request.respuestas()) {
      Set<Long> validas = respuestasValidas.get(item.preguntaId());
      if (validas == null) {
        throw new BusinessRuleException(
            "La pregunta " + item.preguntaId() + " no pertenece al test de la realización");
      }
      if (marcadas.containsKey(item.preguntaId())) {
        throw new BusinessRuleException(
            "La pregunta " + item.preguntaId() + " aparece más de una vez en el envío");
      }
      Set<Long> ids = item.respuestaIds() == null ? Set.of() : new HashSet<>(item.respuestaIds());
      if (!validas.containsAll(ids)) {
        throw new BusinessRuleException(
            "Alguna respuesta enviada no pertenece a la pregunta " + item.preguntaId());
      }
      marcadas.put(item.preguntaId(), ids);
    }
    return marcadas;
  }
}

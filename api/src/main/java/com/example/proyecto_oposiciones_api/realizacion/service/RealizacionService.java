package com.example.proyecto_oposiciones_api.realizacion.service;

import com.example.proyecto_oposiciones_api.common.error.BusinessRuleException;
import com.example.proyecto_oposiciones_api.common.error.ConflictException;
import com.example.proyecto_oposiciones_api.common.error.NotFoundException;
import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.pregunta.domain.Respuesta;
import com.example.proyecto_oposiciones_api.pregunta.repository.RespuestaRepository;
import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.domain.ModoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.domain.RealizacionTest;
import com.example.proyecto_oposiciones_api.realizacion.domain.RespuestaRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.dto.*;
import com.example.proyecto_oposiciones_api.realizacion.dto.FinalizarRealizacionRequest.RespuestaPreguntaRequest;
import com.example.proyecto_oposiciones_api.realizacion.dto.IniciarRealizacionResponse.OpcionRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.dto.IniciarRealizacionResponse.PreguntaRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.dto.ResultadoRealizacionResponse.Opcion;
import com.example.proyecto_oposiciones_api.realizacion.dto.ResultadoRealizacionResponse.ResultadoPregunta;
import com.example.proyecto_oposiciones_api.realizacion.repository.RealizacionTestRepository;
import com.example.proyecto_oposiciones_api.test.domain.Test;
import com.example.proyecto_oposiciones_api.test.domain.TestPregunta;
import com.example.proyecto_oposiciones_api.test.repository.TestPreguntaRepository;
import com.example.proyecto_oposiciones_api.test.repository.TestRepository;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
  private final TestRepository testRepository;
  private final UsuarioRepository usuarioRepository;

  public RealizacionService(
          RealizacionTestRepository realizacionRepository,
          TestPreguntaRepository testPreguntaRepository,
          RespuestaRepository respuestaRepository,
          TestRepository testRepository,
          UsuarioRepository usuarioRepository) {
    this.realizacionRepository = realizacionRepository;
    this.testPreguntaRepository = testPreguntaRepository;
    this.respuestaRepository = respuestaRepository;
    this.testRepository = testRepository;
    this.usuarioRepository = usuarioRepository;
  }

  /** Resultado de iniciar: la realización y si se ha creado ahora o se ha reutilizado (RN-10). */
  public record InicioRealizacion(IniciarRealizacionResponse realizacion, boolean creada) {}

  /**
   * Inicia una realización del test (RN-10, RN-11). Si el usuario ya tiene una EN_CURSO de ese test
   * la reutiliza; si no, crea una nueva. Un test inactivo o sin preguntas no se puede realizar
   * (409). Hace un número fijo de consultas, sin importar cuántas preguntas tenga el test.
   */
  @Transactional
  public InicioRealizacion iniciar(Long testId, String username, ModoRealizacion modo) {
    Test test =
            testRepository.findById(testId).orElseThrow(() -> new NotFoundException("Test", testId));
    if (!test.isActivo()) {
      throw new ConflictException("El test " + testId + " está inactivo y no se puede realizar");
    }
    List<TestPregunta> preguntasTest =
            testPreguntaRepository.findConPreguntaByTestIdOrderByOrdenAsc(testId);
    if (preguntasTest.isEmpty()) {
      throw new ConflictException("El test " + testId + " no tiene preguntas");
    }

    Usuario usuario =
            usuarioRepository
                    .findByUsernameIgnoreCase(username)
                    .orElseThrow(() -> new NotFoundException("Usuario " + username + " no encontrado"));

    Optional<RealizacionTest> enCurso =
            realizacionRepository.findByUsuarioIdAndTestIdAndEstado(
                    usuario.getId(), testId, EstadoRealizacion.EN_CURSO);
    boolean creada = enCurso.isEmpty();
    RealizacionTest realizacion =
            enCurso.orElseGet(
                    () -> {
                      RealizacionTest nueva = new RealizacionTest(usuario, test);
                      nueva.setModo(modo);
                      if (modo == ModoRealizacion.SIMULACRO) {
                        nueva.setTiempoLimiteSegundos(preguntasTest.size() * 90);
                      }
                      return realizacionRepository.save(nueva);
                    });

    return new InicioRealizacion(aRespuestaInicio(realizacion, test, preguntasTest), creada);
  }

  /**
   * Recupera una realización propia que sigue EN_CURSO para reanudarla tras una recarga.
   * Reutiliza el contrato seguro de inicio: nunca incluye si una opción es correcta (RN-11).
   */
  @Transactional(readOnly = true)
  public IniciarRealizacionResponse obtenerEnCurso(Long id, String username) {
    RealizacionTest realizacion =
            realizacionRepository
                    .findByIdAndUsuarioUsernameIgnoreCase(id, username)
                    .orElseThrow(() -> new NotFoundException("Realización", id));
    if (realizacion.getEstado() != EstadoRealizacion.EN_CURSO) {
      throw new ConflictException("La realización " + id + " ya no está en curso");
    }
    Test test = realizacion.getTest();
    List<TestPregunta> preguntasTest =
            testPreguntaRepository.findConPreguntaByTestIdOrderByOrdenAsc(test.getId());
    return aRespuestaInicio(realizacion, test, preguntasTest);
  }

  /** Construye el DTO sin el campo "correcta" (RN-11): las opciones solo llevan id, texto y orden. */
  private IniciarRealizacionResponse aRespuestaInicio(
          RealizacionTest realizacion, Test test, List<TestPregunta> preguntasTest) {
    List<Long> preguntaIds = preguntasTest.stream().map(tp -> tp.getPregunta().getId()).toList();
    Map<Long, List<OpcionRealizacion>> opcionesPorPregunta = new HashMap<>();
    Map<Long, Integer> correctasPorPregunta = new HashMap<>();
    for (Respuesta r : respuestaRepository.findByPreguntaIds(preguntaIds)) {
      opcionesPorPregunta
              .computeIfAbsent(r.getPregunta().getId(), k -> new ArrayList<>())
              .add(new OpcionRealizacion(r.getId(), r.getTexto(), r.getOrden()));
      if (r.isCorrecta()) {
        correctasPorPregunta.merge(r.getPregunta().getId(), 1, Integer::sum);
      }
    }

    BigDecimal maxima = BigDecimal.ZERO;
    List<PreguntaRealizacion> preguntas = new ArrayList<>();
    for (TestPregunta tp : preguntasTest) {
      Pregunta pregunta = tp.getPregunta();
      maxima = maxima.add(tp.getPuntuacion());
      preguntas.add(
              new PreguntaRealizacion(
                      pregunta.getId(),
                      pregunta.getEnunciado(),
                      tp.getOrden(),
                      tp.getPuntuacion(),
                      opcionesPorPregunta.getOrDefault(pregunta.getId(), List.of()),
                      correctasPorPregunta.getOrDefault(pregunta.getId(), 0) > 1));
    }

    return new IniciarRealizacionResponse(
            realizacion.getId(),
            test.getId(),
            test.getNombre(),
            test.getDescripcion(),
            realizacion.getEstado(),
            realizacion.getModo(),
            realizacion.getTiempoLimiteSegundos(),
            realizacion.getFechaInicio(),
            maxima,
            preguntas);
  }

  /** Historial del usuario autenticado, paginado. */
  @Transactional(readOnly = true)
  public Page<RealizacionResumenResponse> historial(
          String username, EstadoRealizacion estado, Pageable pageable) {
    Page<RealizacionTest> pagina =
            estado == null
                    ? realizacionRepository.findByUsuarioUsernameIgnoreCase(username, pageable)
                    : realizacionRepository.findByUsuarioUsernameIgnoreCaseAndEstado(
                    username, estado, pageable);
    return pagina.map(RealizacionResumenResponse::de);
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
    for (TestPregunta tp :
            testPreguntaRepository.findByTestIdOrderByOrdenAsc(realizacion.getTest().getId())) {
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
            realizacion.getModo(),
            realizacion.getTiempoUtilizadoSegundos(),
            realizacion.getFechaInicio(),
            realizacion.getFechaFin(),
            realizacion.getPuntuacionObtenida(),
            realizacion.getPuntuacionMaxima(),
            preguntas);
  }

  /** Devuelve exclusivamente las preguntas falladas, sin revelar las respuestas correctas. */
  @Transactional(readOnly = true)
  public RepasoRealizacionResponse obtenerRepaso(Long id, String username) {
    RealizacionTest realizacion = realizacionFinalizada(id, username);
    List<Pregunta> delTest = falladasDeRealizacion(realizacion);
    return new RepasoRealizacionResponse(
            id, realizacion.getTest().getId(), realizacion.getTest().getNombre(),
            aPreguntasRepaso(delTest));
  }

  /** T-64: todas las preguntas falladas o en blanco del usuario en tests publicados, sin repetir. */
  @Transactional(readOnly = true)
  public RepasoGlobalResponse obtenerRepasoGlobal(String username) {
    return new RepasoGlobalResponse(aPreguntasRepaso(falladasEnTestsActivos(username)));
  }

  /** Corrige un repaso sin crear ni modificar entidades de realización. */
  @Transactional(readOnly = true)
  public ResultadoRepasoResponse corregirRepaso(
          Long id, String username, CorregirRepasoRequest request) {
    RealizacionTest realizacion = realizacionFinalizada(id, username);
    return corregirPreguntas(falladasDeRealizacion(realizacion), request);
  }

  /** T-64: corrige el repaso global sin persistir nada. */
  @Transactional(readOnly = true)
  public ResultadoRepasoResponse corregirRepasoGlobal(
          String username, CorregirRepasoRequest request) {
    return corregirPreguntas(falladasEnTestsActivos(username), request);
  }

  private RealizacionTest realizacionFinalizada(Long id, String username) {
    RealizacionTest realizacion =
            realizacionRepository
                    .findDetalleByIdAndUsuarioUsernameIgnoreCase(id, username)
                    .orElseThrow(() -> new NotFoundException("Realización", id));
    if (realizacion.getEstado() != EstadoRealizacion.FINALIZADA) {
      throw new ConflictException("La realización " + id + " todavía no está finalizada");
    }
    return realizacion;
  }

  /** Preguntas falladas (o en blanco) de una realización, en el orden del test. */
  private List<Pregunta> falladasDeRealizacion(RealizacionTest realizacion) {
    Set<Long> falladas =
            realizacion.getRespuestas().stream()
                    .filter(rr -> !rr.isCorrecta())
                    .map(rr -> rr.getPregunta().getId())
                    .collect(Collectors.toSet());
    return testPreguntaRepository
            .findConPreguntaByTestIdOrderByOrdenAsc(realizacion.getTest().getId())
            .stream()
            .map(TestPregunta::getPregunta)
            .filter(p -> falladas.contains(p.getId()))
            .toList();
  }

  private List<Pregunta> falladasEnTestsActivos(String username) {
    return realizacionRepository.findPreguntasFalladasEnTestsActivos(
            username, EstadoRealizacion.FINALIZADA);
  }

  /** DTO de repaso (T-41 y T-64), sin revelar las soluciones (RN-11). */
  private List<RepasoRealizacionResponse.PreguntaRepaso> aPreguntasRepaso(
          List<Pregunta> delRepaso) {
    Map<Long, List<Respuesta>> opciones = opcionesDe(delRepaso);
    return delRepaso.stream()
            .map(
                    pregunta -> {
                      List<Respuesta> respuestas =
                              opciones.getOrDefault(pregunta.getId(), List.of());
                      boolean multiple =
                              respuestas.stream().filter(Respuesta::isCorrecta).count() > 1;
                      return new RepasoRealizacionResponse.PreguntaRepaso(
                              pregunta.getId(),
                              pregunta.getEnunciado(),
                              multiple,
                              respuestas.stream()
                                      .map(
                                              r ->
                                                      new RepasoRealizacionResponse.OpcionRepaso(
                                                              r.getId(), r.getTexto(), r.getOrden()))
                                      .toList());
                    })
            .toList();
  }

  /** Opciones de todas las preguntas en una sola consulta. */
  private Map<Long, List<Respuesta>> opcionesDe(List<Pregunta> preguntas) {
    Map<Long, List<Respuesta>> opciones = new HashMap<>();
    if (!preguntas.isEmpty()) {
      List<Long> ids = preguntas.stream().map(Pregunta::getId).toList();
      for (Respuesta r : respuestaRepository.findByPreguntaIds(ids)) {
        opciones.computeIfAbsent(r.getPregunta().getId(), k -> new ArrayList<>()).add(r);
      }
    }
    return opciones;
  }

  /** Corrección en memoria común a T-41 y T-64 (RN-09). */
  private ResultadoRepasoResponse corregirPreguntas(
          List<Pregunta> delRepaso, CorregirRepasoRequest request) {
    Set<Long> admitidas = delRepaso.stream().map(Pregunta::getId).collect(Collectors.toSet());
    Map<Long, Set<Long>> marcadas = new HashMap<>();
    for (CorregirRepasoRequest.RespuestaRepaso item : request.respuestas()) {
      if (!admitidas.contains(item.preguntaId()) || marcadas.containsKey(item.preguntaId())) {
        throw new BusinessRuleException(
                "El repaso solo admite una respuesta por pregunta fallada");
      }
      marcadas.put(
              item.preguntaId(),
              item.respuestaIds() == null ? Set.of() : new HashSet<>(item.respuestaIds()));
    }
    Map<Long, List<Respuesta>> opciones = opcionesDe(delRepaso);
    List<ResultadoRepasoResponse.PreguntaCorregida> corregidas = new ArrayList<>();
    int aciertos = 0;
    for (Pregunta pregunta : delRepaso) {
      Long preguntaId = pregunta.getId();
      List<Respuesta> respuestas = opciones.getOrDefault(preguntaId, List.of());
      Set<Long> validas = respuestas.stream().map(Respuesta::getId).collect(Collectors.toSet());
      Set<Long> elegidas = marcadas.getOrDefault(preguntaId, Set.of());
      if (!validas.containsAll(elegidas)) {
        throw new BusinessRuleException(
                "Alguna respuesta no pertenece a la pregunta " + preguntaId);
      }
      Set<Long> correctas =
              respuestas.stream()
                      .filter(Respuesta::isCorrecta)
                      .map(Respuesta::getId)
                      .collect(Collectors.toSet());
      boolean correcta = esCorrecta(elegidas, correctas);
      if (correcta) aciertos++;
      corregidas.add(
              new ResultadoRepasoResponse.PreguntaCorregida(
                      preguntaId,
                      pregunta.getEnunciado(),
                      correcta,
                      elegidas.stream().sorted().toList(),
                      respuestas.stream()
                              .map(
                                      r ->
                                              new ResultadoRepasoResponse.OpcionCorregida(
                                                      r.getId(), r.getTexto(), elegidas.contains(r.getId()), r.isCorrecta()))
                              .toList()));
    }
    return new ResultadoRepasoResponse(aciertos, corregidas.size() - aciertos, corregidas);
  }

  /**
   * Comprueba una pregunta al momento en modo PRÁCTICA (RN-11, RN-14).
   * En modo SIMULACRO se rechaza con 409 para no revelar respuestas correctas antes de finalizar.
   */
  @Transactional(readOnly = true)
  public ComprobarPreguntaResponse comprobarPregunta(
          Long realizacionId, String username, ComprobarPreguntaRequest request) {
    RealizacionTest realizacion =
            realizacionRepository
                    .findById(realizacionId)
                    .filter(r -> r.getUsuario().getUsername().equalsIgnoreCase(username))
                    .orElseThrow(() -> new NotFoundException("Realización", realizacionId));

    if (realizacion.getEstado() != EstadoRealizacion.EN_CURSO) {
      throw new ConflictException("La realización " + realizacionId + " ya está finalizada");
    }
    if (realizacion.getModo() != ModoRealizacion.PRACTICA) {
      throw new ConflictException("Solo se puede comprobar al momento en modo práctica");
    }

    Pregunta pregunta =
            realizacion.getTest().getPreguntas().stream()
                    .map(TestPregunta::getPregunta)
                    .filter(p -> p.getId().equals(request.preguntaId()))
                    .findFirst()
                    .orElseThrow(() -> new NotFoundException("La pregunta no pertenece a este test"));

    Set<Long> correctas =
            pregunta.getRespuestas().stream()
                    .filter(Respuesta::isCorrecta)
                    .map(Respuesta::getId)
                    .collect(Collectors.toSet());

    Set<Long> marcadas =
            request.respuestaIds() == null ? Set.of() : Set.copyOf(request.respuestaIds());
    boolean correcta = esCorrecta(marcadas, correctas);

    return new ComprobarPreguntaResponse(
            pregunta.getId(), correcta, correctas.stream().sorted().toList());
  }

  /**
   * Corrige y finaliza una realización (RN-09, RN-12, RN-14). Crea una {@link RespuestaRealizacion}
   * por cada pregunta del test, también las no respondidas, y guarda las puntuaciones y el tiempo.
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
    int segundos =
            (int)
                    Math.max(
                            0,
                            Duration.between(realizacion.getFechaInicio(), realizacion.getFechaFin())
                                    .getSeconds());
    realizacion.setTiempoUtilizadoSegundos(segundos);
    realizacion.setEstado(EstadoRealizacion.FINALIZADA);
    realizacionRepository.saveAndFlush(realizacion);

    return new ResultadoRealizacionResponse(
            realizacion.getId(),
            realizacion.getTest().getId(),
            realizacion.getEstado(),
            realizacion.getModo(),
            realizacion.getTiempoUtilizadoSegundos(),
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
                                    new Opcion(
                                            r.getId(), r.getTexto(), seleccionadas.contains(r.getId()), r.isCorrecta()))
                    .toList());
  }

  /** RN-09: todo o nada; el conjunto marcado debe coincidir exactamente con el de correctas. */
  static boolean esCorrecta(Set<Long> seleccionadas, Set<Long> correctas) {
    return !correctas.isEmpty() && seleccionadas.equals(correctas);
  }

  /** Válida que preguntas y respuestas enviadas pertenezcan al test y agrupa por pregunta. */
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
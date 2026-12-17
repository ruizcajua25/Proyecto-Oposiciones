package com.example.proyecto_oposiciones_api.test.service;

import com.example.proyecto_oposiciones_api.common.error.ConflictException;
import com.example.proyecto_oposiciones_api.common.error.NotFoundException;
import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.pregunta.repository.PreguntaRepository;
import com.example.proyecto_oposiciones_api.realizacion.repository.RealizacionTestRepository;
import com.example.proyecto_oposiciones_api.test.domain.Test;
import com.example.proyecto_oposiciones_api.test.domain.TestPregunta;
import com.example.proyecto_oposiciones_api.test.dto.PreguntaComposicionRequest;
import com.example.proyecto_oposiciones_api.test.dto.TestComposicionResponse;
import com.example.proyecto_oposiciones_api.test.repository.TestComposicionRepository;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Composición de un test: qué preguntas tiene, con qué puntuación y en qué orden. */
@Service
public class TestComposicionService {

  private final TestComposicionRepository testRepository;
  private final PreguntaRepository preguntaRepository;
  private final RealizacionTestRepository realizacionTestRepository;

  public TestComposicionService(
      TestComposicionRepository testRepository,
      PreguntaRepository preguntaRepository,
      RealizacionTestRepository realizacionTestRepository) {
    this.testRepository = testRepository;
    this.preguntaRepository = preguntaRepository;
    this.realizacionTestRepository = realizacionTestRepository;
  }

  @Transactional(readOnly = true)
  public TestComposicionResponse obtener(Long testId) {
    Test test = buscar(testId);
    return TestComposicionResponse.from(test, realizacionTestRepository.existsByTestId(testId));
  }

  /** Sustituye la composición completa del test (RN-07 y RN-08). */
  @Transactional
  public TestComposicionResponse actualizar(
      Long testId, List<PreguntaComposicionRequest> peticion) {
    Test test = buscar(testId);
    if (realizacionTestRepository.existsByTestId(testId)) {
      throw new ConflictException(
          "El test ya tiene realizaciones: su composición está bloqueada");
    }

    Set<Long> pedidas =
        peticion.stream()
            .map(PreguntaComposicionRequest::preguntaId)
            .collect(Collectors.toSet());
    if (pedidas.size() != peticion.size()) {
      throw new ConflictException("Una pregunta no puede repetirse dentro del mismo test");
    }

    Map<Long, TestPregunta> actuales =
        test.getPreguntas().stream()
            .collect(Collectors.toMap(tp -> tp.getPregunta().getId(), Function.identity()));

    // Todas las comprobaciones van antes de modificar la colección.
    List<Long> idsNuevos = pedidas.stream().filter(id -> !actuales.containsKey(id)).toList();
    Map<Long, Pregunta> nuevas =
        preguntaRepository.findAllById(idsNuevos).stream()
            .collect(Collectors.toMap(Pregunta::getId, Function.identity()));
    idsNuevos.stream()
        .filter(id -> !nuevas.containsKey(id))
        .findFirst()
        .ifPresent(
            id -> {
              throw new NotFoundException("No existe la pregunta con id " + id);
            });

    actuales.forEach(
        (preguntaId, testPregunta) -> {
          if (!pedidas.contains(preguntaId)) {
            test.quitarPregunta(testPregunta);
          }
        });

    // Las que se mantienen se actualizan en su fila: borrarlas y volver a insertarlas violaría la
    // unicidad (test_id, pregunta_id), porque Hibernate ejecuta los INSERT antes que los DELETE.
    List<PreguntaComposicionRequest> ordenada =
        peticion.stream()
            .sorted(Comparator.comparing(PreguntaComposicionRequest::orden))
            .toList();
    int orden = 1;
    for (PreguntaComposicionRequest item : ordenada) {
      var puntuacion = item.puntuacion().setScale(2, RoundingMode.UNNECESSARY);
      TestPregunta existente = actuales.get(item.preguntaId());
      if (existente != null) {
        existente.setPuntuacion(puntuacion);
        existente.setOrden(orden);
      } else {
        test.agregarPregunta(nuevas.get(item.preguntaId()), puntuacion, orden);
      }
      orden++;
    }
    test.marcarComoModificado();

    try {
      testRepository.flush();
    } catch (DataIntegrityViolationException e) {
      // Dos guardados simultáneos del mismo test.
      throw new ConflictException("La composición ha cambiado mientras se guardaba; recárgala");
    }
    return TestComposicionResponse.from(test, false);
  }

  private Test buscar(Long testId) {
    return testRepository
        .findConComposicionById(testId)
        .orElseThrow(() -> new NotFoundException("No existe el test con id " + testId));
  }
}

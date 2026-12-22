package com.example.proyecto_oposiciones_api.realizacion.controller;

import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.dto.*;
import com.example.proyecto_oposiciones_api.realizacion.service.RealizacionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/realizaciones")
public class RealizacionController {

  private static final int TAMANO_MAXIMO = 100;

  private final RealizacionService realizacionService;

  public RealizacionController(RealizacionService realizacionService) {
    this.realizacionService = realizacionService;
  }

  /**
   * Historial del usuario autenticado; por defecto, lo más reciente primero. El parámetro opcional
   * {@code estado} (EN_CURSO | FINALIZADA) filtra por estado; también sirve para contar (T-52).
   */
  @GetMapping
  public PagedModel<RealizacionResumenResponse> historial(
      Authentication authentication,
      Pageable pageable,
      @RequestParam(required = false) EstadoRealizacion estado) {
    int size = Math.min(pageable.getPageSize(), TAMANO_MAXIMO);
    Sort sort = pageable.getSort().isSorted() ? pageable.getSort() : Sort.by(Sort.Direction.DESC, "fechaInicio");
    return new PagedModel<>(
        realizacionService.historial(
            authentication.getName(), estado, PageRequest.of(pageable.getPageNumber(), size, sort)));
  }

  /** Detalle del resultado de una realización propia finalizada. */
  @GetMapping("/{id}")
  public ResultadoRealizacionResponse detalle(@PathVariable Long id, Authentication authentication) {
    return realizacionService.detalle(id, authentication.getName());
  }

  /** Recupera una realización propia EN_CURSO para reanudarla, sin revelar soluciones (RN-11). */
  @GetMapping("/{id}/en-curso")
  public IniciarRealizacionResponse obtenerEnCurso(
          @PathVariable Long id, Authentication authentication) {
    return realizacionService.obtenerEnCurso(id, authentication.getName());
  }


  /** Preguntas falladas de una realización propia, sin incluir las soluciones. */
  @GetMapping("/{id}/repaso")
  public RepasoRealizacionResponse repaso(@PathVariable Long id, Authentication authentication) {
    return realizacionService.obtenerRepaso(id, authentication.getName());
  }

  /** Corrige el repaso de forma efímera: no crea ni actualiza realizaciones. */
  @PostMapping("/{id}/repaso/corregir")
  public ResultadoRepasoResponse corregirRepaso(
          @PathVariable Long id, Authentication authentication,
          @Valid @RequestBody CorregirRepasoRequest request) {
    return realizacionService.corregirRepaso(id, authentication.getName(), request);
  }

  /** T-64: falladas o en blanco de todos los tests publicados, sin soluciones. */
  @GetMapping("/repaso")
  public RepasoGlobalResponse repasoGlobal(Authentication authentication) {
    return realizacionService.obtenerRepasoGlobal(authentication.getName());
  }

  /** T-64: corrección efímera del repaso global. */
  @PostMapping("/repaso/corregir")
  public ResultadoRepasoResponse corregirRepasoGlobal(
          Authentication authentication, @Valid @RequestBody CorregirRepasoRequest request) {
    return realizacionService.corregirRepasoGlobal(authentication.getName(), request);
  }

  /** Comprueba una pregunta al instante (solo permitido en modo PRACTICA). */
  @PostMapping("/{id}/comprobar")
  public ComprobarPreguntaResponse comprobarPregunta(
          @PathVariable Long id,
          Authentication authentication,
          @Valid @RequestBody ComprobarPreguntaRequest request) {
    return realizacionService.comprobarPregunta(id, authentication.getName(), request);
  }

  /** Finaliza una realización del usuario autenticado y devuelve su resultado. */
  @PutMapping("/{id}/finalizar")
  public ResultadoRealizacionResponse finalizar(
      @PathVariable Long id,
      Authentication authentication,
      @Valid @RequestBody FinalizarRealizacionRequest request) {
    return realizacionService.finalizar(id, authentication.getName(), request);
  }
}

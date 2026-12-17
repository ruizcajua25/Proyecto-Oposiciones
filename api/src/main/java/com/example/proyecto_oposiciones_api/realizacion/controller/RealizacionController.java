package com.example.proyecto_oposiciones_api.realizacion.controller;

import com.example.proyecto_oposiciones_api.realizacion.dto.FinalizarRealizacionRequest;
import com.example.proyecto_oposiciones_api.realizacion.dto.RealizacionResumenResponse;
import com.example.proyecto_oposiciones_api.realizacion.dto.ResultadoRealizacionResponse;
import com.example.proyecto_oposiciones_api.realizacion.service.RealizacionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/realizaciones")
public class RealizacionController {

  private static final int TAMANO_MAXIMO = 100;

  private final RealizacionService realizacionService;

  public RealizacionController(RealizacionService realizacionService) {
    this.realizacionService = realizacionService;
  }

  /** Historial del usuario autenticado; por defecto, lo más reciente primero. */
  @GetMapping
  public PagedModel<RealizacionResumenResponse> historial(
      Authentication authentication, Pageable pageable) {
    int size = Math.min(pageable.getPageSize(), TAMANO_MAXIMO);
    Sort sort = pageable.getSort().isSorted() ? pageable.getSort() : Sort.by(Sort.Direction.DESC, "fechaInicio");
    return new PagedModel<>(
        realizacionService.historial(
            authentication.getName(), PageRequest.of(pageable.getPageNumber(), size, sort)));
  }

  /** Detalle del resultado de una realización propia finalizada. */
  @GetMapping("/{id}")
  public ResultadoRealizacionResponse detalle(@PathVariable Long id, Authentication authentication) {
    return realizacionService.detalle(id, authentication.getName());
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

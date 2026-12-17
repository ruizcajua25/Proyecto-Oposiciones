package com.example.proyecto_oposiciones_api.realizacion.controller;

import com.example.proyecto_oposiciones_api.realizacion.dto.FinalizarRealizacionRequest;
import com.example.proyecto_oposiciones_api.realizacion.dto.ResultadoRealizacionResponse;
import com.example.proyecto_oposiciones_api.realizacion.service.RealizacionService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/realizaciones")
public class RealizacionController {

  private final RealizacionService realizacionService;

  public RealizacionController(RealizacionService realizacionService) {
    this.realizacionService = realizacionService;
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

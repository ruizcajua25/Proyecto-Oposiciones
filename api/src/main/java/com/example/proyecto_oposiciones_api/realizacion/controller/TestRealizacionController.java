package com.example.proyecto_oposiciones_api.realizacion.controller;

import com.example.proyecto_oposiciones_api.realizacion.dto.IniciarRealizacionResponse;
import com.example.proyecto_oposiciones_api.realizacion.service.RealizacionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Inicio de realizaciones de un test concreto. Cualquier usuario autenticado puede iniciar. */
@RestController
@RequestMapping("/api/tests/{id}/realizaciones")
public class TestRealizacionController {

  private final RealizacionService realizacionService;

  public TestRealizacionController(RealizacionService realizacionService) {
    this.realizacionService = realizacionService;
  }

  /**
   * Crea una realización EN_CURSO (201) o devuelve la que el usuario ya tenía en curso para ese test
   * (200), según RN-10. Nunca revela las respuestas correctas (RN-11).
   */
  @PostMapping
  @PreAuthorize("isAuthenticated()")
  public ResponseEntity<IniciarRealizacionResponse> iniciar(
      @PathVariable Long id, Authentication authentication) {
    RealizacionService.InicioRealizacion inicio = realizacionService.iniciar(id, authentication.getName());
    HttpStatus status = inicio.creada() ? HttpStatus.CREATED : HttpStatus.OK;
    return ResponseEntity.status(status).body(inicio.realizacion());
  }
}

package com.example.proyecto_oposiciones_api.estadistica.controller;

import com.example.proyecto_oposiciones_api.estadistica.dto.EstadisticasResponse;
import com.example.proyecto_oposiciones_api.estadistica.service.EstadisticaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Estadísticas del usuario autenticado. Solo lectura y solo de sus propias realizaciones. */
@RestController
@RequestMapping("/api/estadisticas")
public class EstadisticaController {

  private final EstadisticaService servicio;

  public EstadisticaController(EstadisticaService servicio) {
    this.servicio = servicio;
  }

  @GetMapping
  @PreAuthorize("isAuthenticated()")
  public EstadisticasResponse obtener(Authentication authentication) {
    return servicio.obtener(authentication.getName());
  }
}

package com.example.proyecto_oposiciones_api.etiqueta.controller;

import com.example.proyecto_oposiciones_api.etiqueta.dto.EtiquetaRequest;
import com.example.proyecto_oposiciones_api.etiqueta.dto.EtiquetaResponse;
import com.example.proyecto_oposiciones_api.etiqueta.service.EtiquetaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lectura: cualquier usuario autenticado (USER y ADMIN). Alta, edición y borrado: solo ADMIN
 * (RN-02).
 */
@RestController
@RequestMapping("/api/etiquetas")
public class EtiquetaController {

  private final EtiquetaService etiquetaService;

  public EtiquetaController(EtiquetaService etiquetaService) {
    this.etiquetaService = etiquetaService;
  }

  @GetMapping
  @PreAuthorize("isAuthenticated()")
  public List<EtiquetaResponse> listar() {
    return etiquetaService.listar();
  }

  @GetMapping("/{id}")
  @PreAuthorize("isAuthenticated()")
  public EtiquetaResponse obtener(@PathVariable Long id) {
    return etiquetaService.obtener(id);
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<EtiquetaResponse> crear(@Valid @RequestBody EtiquetaRequest request) {
    EtiquetaResponse creada = etiquetaService.crear(request);
    return ResponseEntity.created(URI.create("/api/etiquetas/" + creada.id())).body(creada);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public EtiquetaResponse actualizar(
      @PathVariable Long id, @Valid @RequestBody EtiquetaRequest request) {
    return etiquetaService.actualizar(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    etiquetaService.eliminar(id);
    return ResponseEntity.noContent().build();
  }
}

package com.example.proyecto_oposiciones_api.test.controller;

import com.example.proyecto_oposiciones_api.test.dto.TestDetalleResponse;
import com.example.proyecto_oposiciones_api.test.dto.TestEstadoResponse;
import com.example.proyecto_oposiciones_api.test.dto.TestRequest;
import com.example.proyecto_oposiciones_api.test.dto.TestResumenResponse;
import com.example.proyecto_oposiciones_api.test.service.TestService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lectura: cualquier usuario autenticado (el USER solo ve tests activos). Alta, edición y borrado:
 * solo ADMIN (RN-02).
 */
@RestController
@RequestMapping("/api/tests")
public class TestController {

  private static final int TAMANO_MAXIMO = 100;

  private final TestService testService;

  public TestController(TestService testService) {
    this.testService = testService;
  }

  /**
   * Parámetros: {@code page}, {@code size}, {@code sort} (p. ej. {@code nombre,asc}), {@code
   * nombre} (contiene, sin distinguir mayúsculas), {@code etiquetaId} y {@code activo} (solo lo
   * respeta el ADMIN).
   */
  @GetMapping
  @PreAuthorize("isAuthenticated()")
  public PagedModel<TestResumenResponse> listar(
      @RequestParam(required = false) String nombre,
      @RequestParam(required = false) Long etiquetaId,
      @RequestParam(required = false) Boolean activo,
      Pageable pageable,
      Authentication authentication) {
    return new PagedModel<>(
        testService.listar(nombre, etiquetaId, activo, esAdmin(authentication), acotar(pageable)));
  }

  /** Recuento por estado para la cabecera del listado de administración. */
  @GetMapping("/estado")
  @PreAuthorize("hasRole('ADMIN')")
  public TestEstadoResponse estado() {
    return testService.contarPorEstado();
  }

  @GetMapping("/{id}")
  @PreAuthorize("isAuthenticated()")
  public TestDetalleResponse obtener(@PathVariable Long id, Authentication authentication) {
    return testService.obtener(id, esAdmin(authentication));
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<TestDetalleResponse> crear(
      @Valid @RequestBody TestRequest request, Authentication authentication) {
    TestDetalleResponse creado = testService.crear(request, authentication.getName());
    return ResponseEntity.created(URI.create("/api/tests/" + creado.id())).body(creado);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public TestDetalleResponse actualizar(
      @PathVariable Long id, @Valid @RequestBody TestRequest request) {
    return testService.actualizar(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    testService.eliminar(id);
    return ResponseEntity.noContent().build();
  }

  private static boolean esAdmin(Authentication authentication) {
    return authentication.getAuthorities().stream()
        .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
  }

  /** Limita el tamaño de página y fija un orden estable por defecto. */
  private static Pageable acotar(Pageable pageable) {
    int size = Math.min(pageable.getPageSize(), TAMANO_MAXIMO);
    Sort sort =
        pageable.getSort().isSorted()
            ? pageable.getSort()
            : Sort.by(Sort.Order.asc("nombre").ignoreCase(), Sort.Order.asc("id"));
    return PageRequest.of(pageable.getPageNumber(), size, sort);
  }
}

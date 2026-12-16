package com.example.proyecto_oposiciones_api.test.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

/**
 * Cuerpo de alta/edición de un test. ENTIDADES.md §3.3.
 *
 * <p>{@code activo} es opcional: en el alta, si falta, el test se crea activo; en la edición, si
 * falta, no cambia. En la interfaz, activo = "Publicado" e inactivo = "Borrador".
 */
public record TestRequest(
    @NotBlank(message = "el nombre es obligatorio")
    @Size(min = 3, max = 150, message = "el nombre debe tener entre 3 y 150 caracteres")
    String nombre,
    @Size(max = 1000, message = "la descripción admite como máximo 1000 caracteres")
    String descripcion,
    Set<Long> etiquetaIds,
    Boolean activo) {

  public TestRequest {
    nombre = nombre == null ? null : nombre.strip();
    descripcion = descripcion == null || descripcion.isBlank() ? null : descripcion.strip();
    etiquetaIds = etiquetaIds == null ? Set.of() : Set.copyOf(etiquetaIds);
  }
}

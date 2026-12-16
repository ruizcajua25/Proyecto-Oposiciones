package com.example.proyecto_oposiciones_api.etiqueta.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo de alta/edición de una etiqueta. ENTIDADES.md §3.2: 2–30 caracteres.
 *
 * <p>El nombre se recorta (trim) al construirse, de modo que la validación y la comprobación de
 * duplicados trabajan siempre sobre el valor sin espacios sobrantes.
 */
public record EtiquetaRequest(
    @NotBlank(message = "el nombre es obligatorio")
    @Size(min = 2, max = 30, message = "el nombre debe tener entre 2 y 30 caracteres")
    String nombre) {

  public EtiquetaRequest {
    nombre = nombre == null ? null : nombre.strip();
  }
}

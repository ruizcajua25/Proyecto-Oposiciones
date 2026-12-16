package com.example.proyecto_oposiciones_api.test.dto;

import com.example.proyecto_oposiciones_api.etiqueta.dto.EtiquetaResponse;
import com.example.proyecto_oposiciones_api.test.domain.Test;
import java.util.Comparator;
import java.util.List;

/** Elemento del listado: no toca las preguntas, para no cargar colecciones que no se usan. */
public record TestResumenResponse(
    Long id, String nombre, String descripcion, boolean activo, List<EtiquetaResponse> etiquetas) {

  public static TestResumenResponse from(Test test) {
    return new TestResumenResponse(
        test.getId(),
        test.getNombre(),
        test.getDescripcion(),
        test.isActivo(),
        ordenadas(test));
  }

  static List<EtiquetaResponse> ordenadas(Test test) {
    return test.getEtiquetas().stream()
        .map(EtiquetaResponse::from)
        .sorted(Comparator.comparing(EtiquetaResponse::nombre, String.CASE_INSENSITIVE_ORDER))
        .toList();
  }
}

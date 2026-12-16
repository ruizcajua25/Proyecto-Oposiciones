package com.example.proyecto_oposiciones_api.test.dto;

import com.example.proyecto_oposiciones_api.etiqueta.dto.EtiquetaResponse;
import com.example.proyecto_oposiciones_api.test.domain.Test;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record TestDetalleResponse(
    Long id,
    String nombre,
    String descripcion,
    boolean activo,
    List<EtiquetaResponse> etiquetas,
    String creadoPor,
    Instant fechaCreacion,
    Instant fechaModificacion,
    int numeroPreguntas,
    BigDecimal puntuacionMaxima) {

  public static TestDetalleResponse from(Test test) {
    return new TestDetalleResponse(
        test.getId(),
        test.getNombre(),
        test.getDescripcion(),
        test.isActivo(),
        TestResumenResponse.ordenadas(test),
        test.getCreadoPor().getUsername(),
        test.getFechaCreacion(),
        test.getFechaModificacion(),
        test.getPreguntas().size(),
        test.calcularPuntuacionMaxima());
  }
}

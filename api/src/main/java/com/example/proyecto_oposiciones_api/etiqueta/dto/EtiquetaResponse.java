package com.example.proyecto_oposiciones_api.etiqueta.dto;

import com.example.proyecto_oposiciones_api.etiqueta.domain.Etiqueta;

public record EtiquetaResponse(Long id, String nombre) {

  public static EtiquetaResponse from(Etiqueta etiqueta) {
    return new EtiquetaResponse(etiqueta.getId(), etiqueta.getNombre());
  }
}

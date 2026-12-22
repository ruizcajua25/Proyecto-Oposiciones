package com.example.proyecto_oposiciones_api.pregunta.dto;

import com.example.proyecto_oposiciones_api.pregunta.domain.Respuesta;

public record RespuestaResponse(
        Long id,
        String texto,
        boolean correcta,
        Integer orden
) {
    public static RespuestaResponse from(Respuesta respuesta) {
        return new RespuestaResponse(
                respuesta.getId(),
                respuesta.getTexto(),
                respuesta.isCorrecta(),
                respuesta.getOrden()
        );
    }
}

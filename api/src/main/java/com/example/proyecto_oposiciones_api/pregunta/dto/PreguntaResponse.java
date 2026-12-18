package com.example.proyecto_oposiciones_api.pregunta.dto;

import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;

import java.time.Instant;
import java.util.List;

public record PreguntaResponse(
        Long id,
        String enunciado,
        Instant fechaCreacion,
        List<RespuestaResponse> respuestas,
        long numeroTests,
        List<TestAsociadoResponse> tests
) {
    /** {@code tests}: tests en los que está asociada la pregunta (solo informativo). */
    public static PreguntaResponse from(Pregunta pregunta, List<TestAsociadoResponse> tests) {
        List<RespuestaResponse> respuestasDto = pregunta.getRespuestas() == null
                ? List.of()
                : pregunta.getRespuestas().stream()
                        .map(RespuestaResponse::from)
                        .toList();

        return new PreguntaResponse(
                pregunta.getId(),
                pregunta.getEnunciado(),
                pregunta.getFechaCreacion(),
                respuestasDto,
                tests.size(),
                tests
        );
    }
}

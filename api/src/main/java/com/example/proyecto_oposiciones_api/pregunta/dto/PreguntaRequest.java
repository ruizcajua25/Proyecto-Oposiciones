package com.example.proyecto_oposiciones_api.pregunta.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record PreguntaRequest(

        @NotBlank(message = "El enunciado de la pregunta es obligatorio")
        @Size(max = 1000, message = "El enunciado no puede superar los 1000 caracteres")
        String enunciado,

        @NotEmpty(message = "La pregunta debe incluir respuestas")
        @Size(min = 2, max = 6, message = "La pregunta debe tener entre 2 y 6 respuestas")
        @Valid
        List<@NotNull(message = "Las respuestas no pueden ser nulas") RespuestaRequest> respuestas
) {
}

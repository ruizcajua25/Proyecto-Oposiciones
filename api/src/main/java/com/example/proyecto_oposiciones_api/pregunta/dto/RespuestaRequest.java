package com.example.proyecto_oposiciones_api.pregunta.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RespuestaRequest(
        Long id,

        @NotBlank(message = "El texto de la respuesta es obligatorio")
        @Size(max = 500, message = "El texto de la respuesta no puede superar los 500 caracteres")
        String texto,

        @NotNull(message = "Debe indicarse si la respuesta es correcta o no")
        Boolean correcta,

        @Min(value = 1, message = "El orden debe ser mayor o igual a 1")
        Integer orden
) {
}

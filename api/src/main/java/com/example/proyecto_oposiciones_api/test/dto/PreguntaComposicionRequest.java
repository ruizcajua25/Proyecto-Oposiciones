package com.example.proyecto_oposiciones_api.test.dto;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PreguntaComposicionRequest(
        @NotNull(message = "la pregunta es obligatoria") Long preguntaId,
        @NotNull(message = "la puntuación es obligatoria")
        @DecimalMin(value = "0.01", message = "la puntuación debe ser mayor que 0")
        @Digits(integer = 3, fraction = 2, message = "la puntuación admite hasta 999.99")
        BigDecimal puntuacion,
        @NotNull(message = "el orden es obligatorio")
        @Min(value = 1, message = "el orden debe ser 1 o mayor")
        Integer orden
) {
}

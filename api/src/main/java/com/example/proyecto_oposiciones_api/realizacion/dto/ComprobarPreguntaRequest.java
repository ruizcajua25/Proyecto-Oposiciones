package com.example.proyecto_oposiciones_api.realizacion.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;

import java.util.List;

public record ComprobarPreguntaRequest(
        @NotNull Long preguntaId,
        List<Long> respuestaIds) {}

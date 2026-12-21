package com.example.proyecto_oposiciones_api.realizacion.dto;

import java.util.List;

public record ComprobarPreguntaResponse(
        Long preguntaId,
        boolean correcta,
        List<Long> respuestasCorrectas) {}


package com.example.proyecto_oposiciones_api.estadistica.dto;

import java.time.Instant;

public record EstadisticasPorTestResponse(
        Long testId,
        long intentos,
        Double notaMedia,
        Double mejorNota,
        Double ultimaNota,
        Instant ultimaFecha,
        Double tendencia,
        Long tiempoMedioSegundos,
        Double porcentajeAciertos) {}


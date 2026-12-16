package com.example.proyecto_oposiciones_api.test.dto;

/**
 * Recuento global de tests por estado (sin filtros). En la interfaz, "publicados" son los activos
 * y "borradores" los inactivos.
 */
public record TestEstadoResponse(long total, long publicados, long borradores) {}

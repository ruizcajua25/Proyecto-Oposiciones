package com.example.proyecto_oposiciones_api.usuario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Cambio de contraseña del usuario autenticado: exige la actual y valida la nueva. */
public record CambioPasswordRequest(
    @NotBlank @Size(max = 72) String passwordActual,
    @NotBlank
        @Size(min = 8, max = 72, message = "debe tener entre 8 y 72 caracteres")
        @Pattern(
            regexp = "(?=.*\\p{L})(?=.*\\d).*",
            message = "debe contener al menos una letra y un número")
        String passwordNueva) {}

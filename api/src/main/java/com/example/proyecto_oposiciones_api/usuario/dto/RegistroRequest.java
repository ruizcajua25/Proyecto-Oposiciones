package com.example.proyecto_oposiciones_api.usuario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos del registro público. El rol no se recibe: siempre es USER (RN-01). */
public record RegistroRequest(
    @NotBlank
        @Size(min = 3, max = 50)
        @Pattern(regexp = "[A-Za-z0-9._-]*", message = "solo letras, números, '.', '_' y '-'")
        String username,
    @NotBlank @Email @Size(max = 120) String email,
    @NotBlank
        @Size(min = 8, max = 72, message = "debe tener entre 8 y 72 caracteres")
        @Pattern(
            regexp = "(?=.*\\p{L})(?=.*\\d).*",
            message = "debe contener al menos una letra y un número")
        String password) {}

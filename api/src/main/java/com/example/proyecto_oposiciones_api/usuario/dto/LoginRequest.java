package com.example.proyecto_oposiciones_api.usuario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Credenciales de acceso: se puede entrar con el nombre de usuario o con el email. */
public record LoginRequest(
    @NotBlank @Size(max = 120) String username, @NotBlank @Size(max = 72) String password) {}

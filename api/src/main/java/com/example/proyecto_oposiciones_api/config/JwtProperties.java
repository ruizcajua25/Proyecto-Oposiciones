package com.example.proyecto_oposiciones_api.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Propiedades JWT. El secreto viene de JWT_SECRET en prod; la app no arranca si falta o es corto.
 * La caducidad se configura con app.jwt.expiration (por defecto 8 horas).
 */
@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
    @NotBlank @Size(min = 32, message = "el secreto JWT debe tener al menos 32 caracteres") String secret,
    @NotNull @DefaultValue("8h") Duration expiration) {

}

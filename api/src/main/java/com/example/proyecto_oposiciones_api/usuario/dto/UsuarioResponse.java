package com.example.proyecto_oposiciones_api.usuario.dto;

import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import java.time.Instant;

public record UsuarioResponse(
    Long id, String username, String email, Rol rol, Instant fechaCreacion) {

  public static UsuarioResponse de(Usuario u) {
    return new UsuarioResponse(
        u.getId(), u.getUsername(), u.getEmail(), u.getRol(), u.getFechaCreacion());
  }
}

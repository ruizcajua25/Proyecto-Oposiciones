package com.example.proyecto_oposiciones_api.usuario.dto;

import com.example.proyecto_oposiciones_api.security.JwtService.TokenEmitido;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import java.time.Instant;

public record LoginResponse(String token, String tipo, Instant expiraEn, UsuarioResponse usuario) {

  public static LoginResponse de(TokenEmitido emitido, Usuario usuario) {
    return new LoginResponse(
        emitido.token(), "Bearer", emitido.expiraEn(), UsuarioResponse.de(usuario));
  }
}

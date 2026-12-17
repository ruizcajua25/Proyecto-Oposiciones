package com.example.proyecto_oposiciones_api.usuario.controller;

import com.example.proyecto_oposiciones_api.security.JwtService;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.dto.CambioPasswordRequest;
import com.example.proyecto_oposiciones_api.usuario.dto.LoginRequest;
import com.example.proyecto_oposiciones_api.usuario.dto.LoginResponse;
import com.example.proyecto_oposiciones_api.usuario.dto.RegistroRequest;
import com.example.proyecto_oposiciones_api.usuario.dto.UsuarioResponse;
import com.example.proyecto_oposiciones_api.usuario.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final UsuarioService usuarioService;
  private final JwtService jwtService;

  public AuthController(UsuarioService usuarioService, JwtService jwtService) {
    this.usuarioService = usuarioService;
    this.jwtService = jwtService;
  }

  @PostMapping("/register")
  @ResponseStatus(HttpStatus.CREATED)
  public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest request) {
    return UsuarioResponse.de(usuarioService.registrar(request));
  }

  @PostMapping("/login")
  public LoginResponse login(@Valid @RequestBody LoginRequest request) {
    Usuario usuario = usuarioService.autenticar(request);
    return LoginResponse.de(jwtService.emitir(usuario), usuario);
  }

  /** Cambio de contraseña del usuario autenticado (requiere token). */
  @PutMapping("/password")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void cambiarPassword(
      @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CambioPasswordRequest request) {
    usuarioService.cambiarPassword(jwt.getSubject(), request);
  }
}

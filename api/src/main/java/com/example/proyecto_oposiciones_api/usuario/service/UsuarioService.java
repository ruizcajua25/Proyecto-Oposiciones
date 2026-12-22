package com.example.proyecto_oposiciones_api.usuario.service;

import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.dto.CambioPasswordRequest;
import com.example.proyecto_oposiciones_api.usuario.dto.LoginRequest;
import com.example.proyecto_oposiciones_api.usuario.dto.RegistroRequest;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

  private final UsuarioRepository usuarios;
  private final String hashFicticio;
  private final PasswordEncoder passwordEncoder;

  public UsuarioService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
    this.usuarios = usuarios;
    this.passwordEncoder = passwordEncoder;
    this.hashFicticio = passwordEncoder.encode("ficticia-no-valida");
  }

  /** Registro público: el rol siempre es USER (RN-01). */
  @Transactional
  public Usuario registrar(RegistroRequest req) {
    String username = req.username().trim();
    String email = req.email().trim();
    if (usuarios.existsByUsernameIgnoreCase(username)) {
      throw new UsuarioDuplicadoException("El nombre de usuario ya está en uso");
    }
    if (usuarios.existsByEmailIgnoreCase(email)) {
      throw new UsuarioDuplicadoException("El email ya está en uso");
    }
    Usuario usuario =
        new Usuario(username, email, passwordEncoder.encode(req.password()), Rol.USER);
    try {
      return usuarios.saveAndFlush(usuario);
    } catch (DataIntegrityViolationException e) {
      // Carrera entre la comprobación y el insert: la restricción única de la BD tiene la última
      throw new UsuarioDuplicadoException("El nombre de usuario o el email ya están en uso");
    }
  }

  /**
   * Valida credenciales (usuario o email + contraseña). Mismo error para usuario inexistente,
   * contraseña incorrecta o cuenta desactivada, para no revelar qué usuarios existen.
   */
  @Transactional(readOnly = true)
  public Usuario autenticar(LoginRequest req) {
    String id = req.username().trim();
    Usuario usuario =
        usuarios
            .findByUsernameIgnoreCase(id)
            .or(() -> usuarios.findByEmailIgnoreCase(id))
            .orElse(null);
    // Se compara siempre contra un hash para que el tiempo de respuesta no delate si existe
    String hash = usuario != null ? usuario.getPassword() : hashFicticio;
    boolean coincide = passwordEncoder.matches(req.password(), hash);
    if (usuario == null || !coincide || !usuario.isActivo()) {
      throw new BadCredentialsException("Credenciales no válidas");
    }
    return usuario;
  }

  /**
   * Cambia la contraseña del usuario identificado por su username (el del token). Exige la
   * actual; la nueva debe ser distinta. Se guarda siempre como hash BCrypt.
   */
  @Transactional
  public void cambiarPassword(String username, CambioPasswordRequest req) {
    Usuario usuario =
        usuarios
            .findByUsernameIgnoreCase(username)
            .filter(Usuario::isActivo)
            .orElseThrow(() -> new BadCredentialsException("Usuario no válido"));
    if (!passwordEncoder.matches(req.passwordActual(), usuario.getPassword())) {
      throw new PasswordIncorrectaException("La contraseña actual no es correcta");
    }
    if (req.passwordActual().equals(req.passwordNueva())) {
      throw new PasswordIncorrectaException("La nueva contraseña debe ser distinta de la actual");
    }
    usuario.setPassword(passwordEncoder.encode(req.passwordNueva()));
  }
}

package com.example.proyecto_oposiciones_api.config;

import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea el primer ADMIN en {@code prod} a partir de variables de entorno ({@code ADMIN_USERNAME},
 * {@code ADMIN_EMAIL}, {@code ADMIN_PASSWORD}); ninguna credencial vive en el repositorio.
 *
 * <p>Reglas: si no hay variables, no hace nada (la base queda vacía); si ya existe algún ADMIN,
 * tampoco, así que reiniciar la API no recrea ni modifica nada; si las variables están a medias o
 * no cumplen las reglas del registro, la API no arranca y explica el motivo.
 */
@Component
@Profile("prod")
public class AdminInicialProd implements CommandLineRunner {

  private static final Logger log = LoggerFactory.getLogger(AdminInicialProd.class);
  private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9._-]{3,50}");
  private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+");
  private static final Pattern PASSWORD = Pattern.compile("(?=.*\\p{L})(?=.*\\d).{8,72}");

  private final UsuarioRepository usuarios;
  private final PasswordEncoder encoder;
  private final String username;
  private final String email;
  private final String password;

  public AdminInicialProd(
      UsuarioRepository usuarios,
      PasswordEncoder encoder,
      @Value("${app.admin-inicial.username:}") String username,
      @Value("${app.admin-inicial.email:}") String email,
      @Value("${app.admin-inicial.password:}") String password) {
    this.usuarios = usuarios;
    this.encoder = encoder;
    this.username = username.strip();
    this.email = email.strip();
    this.password = password;
  }

  @Override
  public void run(String... args) {
    if (username.isEmpty() && email.isEmpty() && password.isEmpty()) {
      log.info("ADMIN inicial: sin ADMIN_USERNAME/ADMIN_EMAIL/ADMIN_PASSWORD; no se crea ninguno");
      return;
    }
    if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
      throw new IllegalStateException(
          "ADMIN inicial incompleto: define ADMIN_USERNAME, ADMIN_EMAIL y ADMIN_PASSWORD a la vez");
    }
    if (usuarios.existsByRol(Rol.ADMIN)) {
      log.info("ADMIN inicial: ya existe un ADMIN; no se crea otro");
      return;
    }
    validar();
    usuarios.save(new Usuario(username, email, encoder.encode(password), Rol.ADMIN));
    log.info("ADMIN inicial: creado el usuario '{}'", username);
  }

  private void validar() {
    if (!USERNAME.matcher(username).matches()) {
      throw new IllegalStateException(
          "ADMIN_USERNAME no válido: 3 a 50 caracteres entre letras, números, '.', '_' y '-'");
    }
    if (email.length() > 120 || !EMAIL.matcher(email).matches()) {
      throw new IllegalStateException("ADMIN_EMAIL no válido");
    }
    if (!PASSWORD.matcher(password).matches()) {
      throw new IllegalStateException(
          "ADMIN_PASSWORD no válida: de 8 a 72 caracteres, con al menos una letra y un número");
    }
    if (usuarios.existsByUsernameIgnoreCase(username) || usuarios.existsByEmailIgnoreCase(email)) {
      throw new IllegalStateException(
          "ADMIN_USERNAME o ADMIN_EMAIL ya pertenecen a un usuario que no es ADMIN");
    }
  }
}

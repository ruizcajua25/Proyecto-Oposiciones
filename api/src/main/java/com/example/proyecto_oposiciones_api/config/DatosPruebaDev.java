package com.example.proyecto_oposiciones_api.config;

import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Datos de prueba, solo en dev (ENTIDADES.md §7: admin y user, etiquetas, preguntas, tests y
 * realizaciones).
 * TODO: rellenar cuando existan las entidades y repositorios (tarjeta T-30).
 */
@Configuration
@Profile("dev")
public class DatosPruebaDev {

  @Bean
  CommandLineRunner cargarDatosPrueba(UsuarioRepository usuarios, PasswordEncoder encoder) {
    return args -> {
      // Credenciales de desarrollo: admin / Admin1234 y user / User1234
      crearSiNoExiste(usuarios, encoder, "admin", "admin@example.com", "Admin1234", Rol.ADMIN);
      crearSiNoExiste(usuarios, encoder, "user", "user@example.com", "User1234", Rol.USER);
      // el resto se irá completando con las entidades
    };
  }

  private static void crearSiNoExiste(UsuarioRepository usuarios, PasswordEncoder encoder,
      String username, String email, String password, Rol rol) {
    if (!usuarios.existsByUsernameIgnoreCase(username)) {
      usuarios.save(new Usuario(username, email, encoder.encode(password), rol));
    }
  }
}

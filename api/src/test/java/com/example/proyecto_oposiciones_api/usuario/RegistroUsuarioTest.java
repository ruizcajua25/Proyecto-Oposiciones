package com.example.proyecto_oposiciones_api.usuario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class RegistroUsuarioTest {

  @Autowired MockMvc mockMvc;
  @Autowired UsuarioRepository usuarios;
  @Autowired PasswordEncoder passwordEncoder;

  private ResultActions registrar(String json) throws Exception {
    return mockMvc.perform(
        post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(json));
  }

  private static String json(String username, String email, String password) {
    return """
        {"username":"%s","email":"%s","password":"%s"}"""
        .formatted(username, email, password);
  }

  @Test
  void registroCorrectoCreaUsuarioConRolUserYPasswordHasheada() throws Exception {
    registrar(json("ana.perez", "ana@example.com", "Secreta123"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.username").value("ana.perez"))
        .andExpect(jsonPath("$.rol").value("USER"))
        .andExpect(jsonPath("$.password").doesNotExist());

    Usuario guardado = usuarios.findAll().stream()
        .filter(u -> u.getUsername().equals("ana.perez")).findFirst().orElseThrow();
    assertThat(guardado.getPassword()).isNotEqualTo("Secreta123");
    assertThat(passwordEncoder.matches("Secreta123", guardado.getPassword())).isTrue();
  }

  @Test
  void elRolEnviadoPorElClienteSeIgnora() throws Exception {
    registrar("""
        {"username":"intruso","email":"intruso@example.com","password":"Secreta123","rol":"ADMIN"}""")
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.rol").value(Rol.USER.name()));
  }

  @Test
  void usernameDuplicadoDevuelve409ProblemDetails() throws Exception {
    registrar(json("repetido", "uno@example.com", "Secreta123")).andExpect(status().isCreated());
    registrar(json("REPETIDO", "otro@example.com", "Secreta123"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409))
        .andExpect(jsonPath("$.detail").exists());
  }

  @Test
  void emailDuplicadoDevuelve409() throws Exception {
    registrar(json("user.a", "dup@example.com", "Secreta123")).andExpect(status().isCreated());
    registrar(json("user.b", "DUP@example.com", "Secreta123")).andExpect(status().isConflict());
  }

  @Test
  void datosInvalidosDevuelven400() throws Exception {
    registrar(json("ab", "no-es-email", "corta")).andExpect(status().isBadRequest());
    registrar(json("sin.numero", "x@example.com", "SoloLetrasAqui"))
        .andExpect(status().isBadRequest());
    registrar(json("carácter raro!", "y@example.com", "Secreta123"))
        .andExpect(status().isBadRequest());
    registrar("{}").andExpect(status().isBadRequest());
  }
}

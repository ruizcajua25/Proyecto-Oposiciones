package com.example.proyecto_oposiciones_api.usuario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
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
class CambioPasswordTest {

  private static final String USUARIO = "pwd.user";

  @Autowired MockMvc mockMvc;
  @Autowired UsuarioRepository usuarios;
  @Autowired PasswordEncoder encoder;

  @BeforeEach
  void datos() {
    Usuario u =
        usuarios
            .findByUsernameIgnoreCase(USUARIO)
            .orElseGet(() -> new Usuario(USUARIO, "pwd.user@example.com", "", Rol.USER));
    u.setPassword(encoder.encode("Secreta123"));
    usuarios.save(u);
  }

  private String token(String password) throws Exception {
    String cuerpo =
        mockMvc
            .perform(
                post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(USUARIO, password)))
            .andReturn()
            .getResponse()
            .getContentAsString();
    return JsonPath.read(cuerpo, "$.token");
  }

  private ResultActions cambiar(String token, String actual, String nueva) throws Exception {
    var req =
        put("/api/auth/password")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"passwordActual\":\"%s\",\"passwordNueva\":\"%s\"}".formatted(actual, nueva));
    if (token != null) {
      req.header("Authorization", "Bearer " + token);
    }
    return mockMvc.perform(req);
  }

  @Test
  void cambioCorrectoGuardaHashYPermiteEntrarConLaNueva() throws Exception {
    cambiar(token("Secreta123"), "Secreta123", "NuevaClave456").andExpect(status().isNoContent());

    String hash = usuarios.findByUsernameIgnoreCase(USUARIO).orElseThrow().getPassword();
    assertThat(hash).isNotEqualTo("NuevaClave456");
    assertThat(encoder.matches("NuevaClave456", hash)).isTrue();
    mockMvc
        .perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"%s\",\"password\":\"Secreta123\"}".formatted(USUARIO)))
        .andExpect(status().isUnauthorized());
    assertThat(token("NuevaClave456")).isNotBlank();
  }

  @Test
  void passwordActualIncorrectaDevuelve400ProblemDetails() throws Exception {
    cambiar(token("Secreta123"), "Equivocada1", "NuevaClave456")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.detail").value("La contraseña actual no es correcta"));
    assertThat(encoder.matches("Secreta123", usuarios.findByUsernameIgnoreCase(USUARIO).orElseThrow().getPassword()))
        .isTrue();
  }

  @Test
  void nuevaInvalidaDevuelve400() throws Exception {
    String t = token("Secreta123");
    cambiar(t, "Secreta123", "corta1").andExpect(status().isBadRequest());
    cambiar(t, "Secreta123", "SoloLetrasAqui").andExpect(status().isBadRequest());
  }

  @Test
  void nuevaIgualALaActualDevuelve400() throws Exception {
    cambiar(token("Secreta123"), "Secreta123", "Secreta123").andExpect(status().isBadRequest());
  }

  @Test
  void sinTokenDevuelve401() throws Exception {
    cambiar(null, "Secreta123", "NuevaClave456").andExpect(status().isUnauthorized());
  }
}

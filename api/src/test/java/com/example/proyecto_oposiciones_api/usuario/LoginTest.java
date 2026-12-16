package com.example.proyecto_oposiciones_api.usuario;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class LoginTest {

  @Autowired MockMvc mockMvc;
  @Autowired UsuarioRepository usuarios;
  @Autowired PasswordEncoder encoder;

  @BeforeEach
  void datos() {
    guardar("login.user", "login.user@example.com", "Secreta123", Rol.USER, true);
    guardar("login.admin", "login.admin@example.com", "Secreta123", Rol.ADMIN, true);
    guardar("login.baja", "login.baja@example.com", "Secreta123", Rol.USER, false);
  }

  private void guardar(String u, String e, String p, Rol rol, boolean activo) {
    if (usuarios.existsByUsernameIgnoreCase(u)) {
      return;
    }
    Usuario usuario = new Usuario(u, e, encoder.encode(p), rol);
    usuario.setActivo(activo);
    usuarios.save(usuario);
  }

  private ResultActions login(String usuario, String password) throws Exception {
    return mockMvc.perform(
        post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"username":"%s","password":"%s"}""".formatted(usuario, password)));
  }

  private String token(String usuario) throws Exception {
    String cuerpo = login(usuario, "Secreta123").andReturn().getResponse().getContentAsString();
    return JsonPath.read(cuerpo, "$.token");
  }

  @Test
  void credencialesValidasDevuelvenTokenYUsuario() throws Exception {
    login("login.user", "Secreta123")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").isNotEmpty())
        .andExpect(jsonPath("$.tipo").value("Bearer"))
        .andExpect(jsonPath("$.usuario.rol").value("USER"))
        .andExpect(jsonPath("$.usuario.password").doesNotExist());
  }

  @Test
  void tambienSePuedeEntrarConElEmail() throws Exception {
    login("login.admin@example.com", "Secreta123")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.usuario.rol").value("ADMIN"));
  }

  @Test
  void contrasenaIncorrectaUsuarioInexistenteOCuentaDesactivadaDan401() throws Exception {
    for (String[] c : new String[][] {
        {"login.user", "Incorrecta1"}, {"nadie", "Secreta123"}, {"login.baja", "Secreta123"}}) {
      login(c[0], c[1])
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.title").value("No autenticado"));
    }
  }

  @Test
  void peticionSinCamposDa400() throws Exception {
    login("", "").andExpect(status().isBadRequest());
  }

  @Test
  void sinTokenDa401ConProblemDetails() throws Exception {
    mockMvc.perform(get("/api/etiquetas"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401));
  }

  @Test
  void tokenInvalidoDa401() throws Exception {
    mockMvc.perform(get("/api/etiquetas").header("Authorization", "Bearer abc.def.ghi"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void userConTokenAccedeALecturaPeroNoAGestion() throws Exception {
    String token = token("login.user");
    mockMvc.perform(get("/api/etiquetas").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk());
    mockMvc.perform(
            post("/api/etiquetas")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"etiqueta-valida\"}"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.status").value(403));
  }

  @Test
  void adminConTokenPuedeGestionar() throws Exception {
    mockMvc.perform(
            post("/api/etiquetas")
                .header("Authorization", "Bearer " + token("login.admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"login-etiqueta\"}"))
        .andExpect(status().isCreated());
  }
}

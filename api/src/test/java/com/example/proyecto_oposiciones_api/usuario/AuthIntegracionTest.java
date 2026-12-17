package com.example.proyecto_oposiciones_api.usuario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * T-32: integración de autenticación y autorización de punta a punta (registro, login, token,
 * roles). Cubre el flujo feliz, el 401 (sin token o token no válido) y el 403 (rol insuficiente).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class AuthIntegracionTest {

  private static final String CLAVE = "Secreta123";
  private static final String ADMIN = "t32.admin";
  private static final String USER = "t32.user";

  @Autowired MockMvc mockMvc;
  @Autowired UsuarioRepository usuarios;
  @Autowired PasswordEncoder encoder;
  @Autowired JwtEncoder jwtEncoder;

  @BeforeEach
  void datos() {
    guardar(ADMIN, Rol.ADMIN);
    guardar(USER, Rol.USER);
  }

  private void guardar(String username, Rol rol) {
    if (!usuarios.existsByUsernameIgnoreCase(username)) {
      usuarios.save(new Usuario(username, username + "@example.com", encoder.encode(CLAVE), rol));
    }
  }

  // ---------- Utilidades ----------

  private static MediaType json() {
    return MediaType.APPLICATION_JSON;
  }

  private ResultActions registrar(String username, String email, String password, String extra)
      throws Exception {
    return mockMvc.perform(
        post("/api/auth/register")
            .contentType(json())
            .content(
                "{\"username\":\"%s\",\"email\":\"%s\",\"password\":\"%s\"%s}"
                    .formatted(username, email, password, extra)));
  }

  private ResultActions login(String username, String password) throws Exception {
    return mockMvc.perform(
        post("/api/auth/login")
            .contentType(json())
            .content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password)));
  }

  private String token(String username, String password) throws Exception {
    String cuerpo = login(username, password).andReturn().getResponse().getContentAsString();
    return JsonPath.read(cuerpo, "$.token");
  }

  private ResultActions llamar(MockHttpServletRequestBuilder req, String token) throws Exception {
    if (token != null) {
      req.header("Authorization", "Bearer " + token);
    }
    return mockMvc.perform(req);
  }

  /** Token firmado con la clave indicada (la buena o una ajena), con rol y caducidad a medida. */
  private String tokenFirmado(
      JwtEncoder encoder, String username, String rol, Instant caduca) {
    JwtClaimsSet claims =
        JwtClaimsSet.builder()
            .subject(username)
            .claim("rol", rol)
            .issuedAt(caduca.minus(1, ChronoUnit.HOURS))
            .expiresAt(caduca)
            .build();
    return encoder
        .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
        .getTokenValue();
  }

  /** Rutas reservadas al ADMIN que no necesitan cuerpo (la validación va antes que el rol). */
  private record Ruta(HttpMethod metodo, String url) {
    MockHttpServletRequestBuilder peticion() {
      return switch (metodo.name()) {
        case "GET" -> get(url);
        case "DELETE" -> delete(url);
        default -> throw new IllegalStateException(metodo.name());
      };
    }
  }

  private static final List<Ruta> SOLO_ADMIN =
      List.of(
          new Ruta(HttpMethod.GET, "/api/preguntas"),
          new Ruta(HttpMethod.GET, "/api/preguntas/999999"),
          new Ruta(HttpMethod.DELETE, "/api/preguntas/999999"),
          new Ruta(HttpMethod.GET, "/api/tests/estado"),
          new Ruta(HttpMethod.DELETE, "/api/tests/999999"),
          new Ruta(HttpMethod.GET, "/api/tests/999999/preguntas"),
          new Ruta(HttpMethod.DELETE, "/api/etiquetas/999999"));

  private static final List<Ruta> CUALQUIER_USUARIO =
      List.of(
          new Ruta(HttpMethod.GET, "/api/tests"),
          new Ruta(HttpMethod.GET, "/api/etiquetas"));

  // ---------- Flujo feliz ----------

  @Test
  void flujoCompletoRegistroLoginUsoYCambioDePassword() throws Exception {
    registrar("t32.flujo", "t32.flujo@example.com", CLAVE, "").andExpect(status().isCreated());

    String token = token("t32.flujo", CLAVE);
    llamar(get("/api/tests"), token).andExpect(status().isOk());
    llamar(get("/api/etiquetas"), token).andExpect(status().isOk());

    llamar(
            put("/api/auth/password")
                .contentType(json())
                .content("{\"passwordActual\":\"%s\",\"passwordNueva\":\"Nueva456Clave\"}".formatted(CLAVE)),
            token)
        .andExpect(status().isNoContent());

    login("t32.flujo", CLAVE).andExpect(status().isUnauthorized());
    login("t32.flujo", "Nueva456Clave")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.usuario.username").value("t32.flujo"))
        .andExpect(jsonPath("$.usuario.rol").value("USER"));
  }

  @Test
  void loginPorEmailTambienDaTokenUtilizable() throws Exception {
    String token = token(USER + "@example.com", CLAVE);
    llamar(get("/api/tests"), token).andExpect(status().isOk());
  }

  @Test
  void rutasPublicasNoPidenToken() throws Exception {
    mockMvc.perform(get("/api/health")).andExpect(status().isOk());
  }

  // ---------- 401: sin autenticar o token no válido ----------

  @Test
  void rutasProtegidasSinTokenDan401ConProblemDetails() throws Exception {
    for (Ruta ruta : SOLO_ADMIN) {
      llamar(ruta.peticion(), null)
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.status").value(401));
    }
    for (Ruta ruta : CUALQUIER_USUARIO) {
      llamar(ruta.peticion(), null).andExpect(status().isUnauthorized());
    }
    llamar(put("/api/auth/password").contentType(json()).content("{}"), null)
        .andExpect(status().isUnauthorized());
  }

  @Test
  void tokenCaducadoDa401() throws Exception {
    String caducado =
        tokenFirmado(jwtEncoder, ADMIN, "ADMIN", Instant.now().minus(10, ChronoUnit.MINUTES));
    llamar(get("/api/etiquetas"), caducado).andExpect(status().isUnauthorized());
  }

  @Test
  void tokenFirmadoConOtroSecretoDa401AunqueDigaSerAdmin() throws Exception {
    JwtEncoder ajeno =
        new NimbusJwtEncoder(
            new ImmutableSecret<>(
                new SecretKeySpec(
                    "otro-secreto-distinto-de-al-menos-32-caracteres".getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256")));
    String falso = tokenFirmado(ajeno, USER, "ADMIN", Instant.now().plus(1, ChronoUnit.HOURS));
    llamar(get("/api/tests/estado"), falso).andExpect(status().isUnauthorized());
  }

  @Test
  void tokenManipuladoParaSubirDeRolDa401() throws Exception {
    // Se cambia el payload de un token de USER por uno con rol ADMIN, manteniendo la firma
    String[] partes = token(USER, CLAVE).split("\\.");
    String payload =
        new String(Base64.getUrlDecoder().decode(partes[1]), StandardCharsets.UTF_8)
            .replace("\"rol\":\"USER\"", "\"rol\":\"ADMIN\"");
    String manipulado =
        partes[0] + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes(StandardCharsets.UTF_8)) + "." + partes[2];
    llamar(get("/api/tests/estado"), manipulado).andExpect(status().isUnauthorized());
  }

  @Test
  void tokenSinFirmaAlgNoneDa401() throws Exception {
    Base64.Encoder b64 = Base64.getUrlEncoder().withoutPadding();
    String cabecera = b64.encodeToString("{\"alg\":\"none\"}".getBytes(StandardCharsets.UTF_8));
    String cuerpo =
        b64.encodeToString(
            "{\"sub\":\"t32.admin\",\"rol\":\"ADMIN\",\"exp\":4102444800}"
                .getBytes(StandardCharsets.UTF_8));
    llamar(get("/api/tests/estado"), cabecera + "." + cuerpo + ".").andExpect(status().isUnauthorized());
  }

  @Test
  void cabeceraAuthorizationMalFormadaDa401() throws Exception {
    mockMvc
        .perform(get("/api/tests").header("Authorization", "Basic dXNlcjpwYXNz"))
        .andExpect(status().isUnauthorized());
    mockMvc
        .perform(get("/api/tests").header("Authorization", "Bearer "))
        .andExpect(status().isUnauthorized());
  }

  // ---------- 403: autenticado pero sin permiso ----------

  @Test
  void userNoPuedeUsarLasRutasDeAdminYRecibe403ConProblemDetails() throws Exception {
    String token = token(USER, CLAVE);
    for (Ruta ruta : SOLO_ADMIN) {
      llamar(ruta.peticion(), token)
          .andExpect(status().isForbidden())
          .andExpect(jsonPath("$.status").value(403));
    }
    llamar(post("/api/etiquetas").contentType(json()).content("{\"nombre\":\"t32-prohibida\"}"), token)
        .andExpect(status().isForbidden());
  }

  @Test
  void userPuedeUsarLasRutasDeCualquierUsuario() throws Exception {
    String token = token(USER, CLAVE);
    for (Ruta ruta : CUALQUIER_USUARIO) {
      llamar(ruta.peticion(), token).andExpect(status().isOk());
    }
  }

  @Test
  void adminSuperaLaAutorizacionEnTodasLasRutasDeAdmin() throws Exception {
    String token = token(ADMIN, CLAVE);
    for (Ruta ruta : SOLO_ADMIN) {
      int estado = llamar(ruta.peticion(), token).andReturn().getResponse().getStatus();
      // Pasa el filtro de seguridad: puede ser 200 o 404 (recurso inexistente), nunca 401/403
      assertThat(estado).as("%s %s", ruta.metodo(), ruta.url()).isNotIn(401, 403);
    }
    llamar(post("/api/etiquetas").contentType(json()).content("{\"nombre\":\"t32-permitida\"}"), token)
        .andExpect(status().isCreated());
  }

  @Test
  void registrarseConRolAdminNoDaPermisosDeAdmin() throws Exception {
    registrar("t32.intruso", "t32.intruso@example.com", CLAVE, ",\"rol\":\"ADMIN\"")
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.rol").value("USER"));

    String token = token("t32.intruso", CLAVE);
    llamar(get("/api/tests/estado"), token).andExpect(status().isForbidden());
  }

  @Test
  void cuentaDesactivadaNoPuedeIniciarSesion() throws Exception {
    guardar("t32.baja", Rol.USER);
    Usuario u = usuarios.findByUsernameIgnoreCase("t32.baja").orElseThrow();
    u.setActivo(false);
    usuarios.save(u);
    login("t32.baja", CLAVE).andExpect(status().isUnauthorized());
  }
}

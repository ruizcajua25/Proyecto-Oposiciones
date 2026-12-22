package com.example.proyecto_oposiciones_api.realizacion;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.pregunta.repository.PreguntaRepository;
import com.example.proyecto_oposiciones_api.realizacion.domain.RealizacionTest;
import com.example.proyecto_oposiciones_api.realizacion.repository.RealizacionTestRepository;
import com.example.proyecto_oposiciones_api.test.repository.TestRepository;
import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class ConsultaRealizacionTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private UsuarioRepository usuarioRepository;
  @Autowired private PreguntaRepository preguntaRepository;
  @Autowired private TestRepository testRepository;
  @Autowired private RealizacionTestRepository realizacionRepository;

  private Pregunta p1;
  private Pregunta p2;
  private RealizacionTest finalizada;
  private RealizacionTest enCurso;

  @BeforeEach
  void setUp() throws Exception {
    Usuario admin = usuarioRepository.save(new Usuario("admincon", "admincon@test.com", "123456", Rol.ADMIN));
    Usuario ana = usuarioRepository.save(new Usuario("anacon", "anacon@test.com", "123456", Rol.USER));
    usuarioRepository.save(new Usuario("otrocon", "otrocon@test.com", "123456", Rol.USER));

    p1 = pregunta("Primera", admin, true, false);
    p2 = pregunta("Segunda", admin, false, true, true);
    com.example.proyecto_oposiciones_api.test.domain.Test test =
        new com.example.proyecto_oposiciones_api.test.domain.Test("Test consulta", null, admin);
    test.agregarPregunta(p1, new BigDecimal("2.00"), 1);
    test.agregarPregunta(p2, new BigDecimal("1.00"), 2);
    testRepository.save(test);

    finalizada = realizacionRepository.save(new RealizacionTest(ana, test));
    enCurso = realizacionRepository.save(new RealizacionTest(ana, test));
  }

  private void finalizarComoAna() throws Exception {
    Long acierto = p1.getRespuestas().get(0).getId();
    Long fallo = p2.getRespuestas().get(0).getId();
    String body =
        "{\"respuestas\":[{\"preguntaId\":%d,\"respuestaIds\":[%d]},{\"preguntaId\":%d,\"respuestaIds\":[%d]}]}"
            .formatted(p1.getId(), acierto, p2.getId(), fallo);
    mockMvc
        .perform(
            put("/api/realizaciones/{id}/finalizar", finalizada.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
        .andExpect(status().isOk());
  }

  @Test
  @WithMockUser(username = "anacon")
  void detalle_muestraElegidasCorrectasYPuntuacion() throws Exception {
    finalizarComoAna();
    mockMvc
        .perform(get("/api/realizaciones/{id}", finalizada.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.puntuacionObtenida").value(2.0))
        .andExpect(jsonPath("$.puntuacionMaxima").value(3.0))
        .andExpect(jsonPath("$.preguntas.length()").value(2))
        .andExpect(jsonPath("$.preguntas[0].enunciado").value("Primera"))
        .andExpect(jsonPath("$.preguntas[0].correcta").value(true))
        .andExpect(jsonPath("$.preguntas[0].respuestasSeleccionadas.length()").value(1))
        .andExpect(jsonPath("$.preguntas[0].respuestasCorrectas.length()").value(1))
        .andExpect(jsonPath("$.preguntas[0].opciones.length()").value(2))
        .andExpect(jsonPath("$.preguntas[0].opciones[0].seleccionada").value(true))
        .andExpect(jsonPath("$.preguntas[1].correcta").value(false))
        .andExpect(jsonPath("$.preguntas[1].puntuacionObtenida").value(0.0));
  }

  @Test
  @WithMockUser(username = "otrocon")
  void detalleDeOtroUsuario_devuelve404() throws Exception {
    finalizarComoAnaAutenticada();
    mockMvc.perform(get("/api/realizaciones/{id}", finalizada.getId())).andExpect(status().isNotFound());
  }

  @Test
  @WithMockUser(username = "anacon")
  void obtenerEnCurso_devuelvePreguntasYOpcionesSinCorrecta() throws Exception {
    mockMvc
        .perform(get("/api/realizaciones/{id}/en-curso", enCurso.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(enCurso.getId()))
        .andExpect(jsonPath("$.estado").value("EN_CURSO"))
        .andExpect(jsonPath("$.preguntas.length()").value(2))
        .andExpect(jsonPath("$.preguntas[0].opciones.length()").value(2))
        .andExpect(jsonPath("$.preguntas[0].multiple").value(false))
        .andExpect(jsonPath("$.preguntas[0].opciones[0].texto").value("Opción 0"))
        .andExpect(jsonPath("$.preguntas[0].opciones[0].correcta").doesNotExist())
        .andExpect(jsonPath("$.preguntas[1].multiple").value(true))
        .andExpect(jsonPath("$.preguntas[1].opciones[0].correcta").doesNotExist());
  }

  @Test
  @WithMockUser(username = "otrocon")
  void obtenerEnCursoDeOtroUsuario_devuelve404() throws Exception {
    mockMvc.perform(get("/api/realizaciones/{id}/en-curso", enCurso.getId()))
        .andExpect(status().isNotFound());
  }

  @Test
  @WithMockUser(username = "anacon")
  void obtenerEnCursoSiFinalizada_devuelve409() throws Exception {
    finalizarComoAna();
    mockMvc.perform(get("/api/realizaciones/{id}/en-curso", finalizada.getId()))
        .andExpect(status().isConflict());
  }

  @Test
  @WithMockUser(username = "anacon")
  void detalleEnCurso_devuelve409() throws Exception {
    mockMvc.perform(get("/api/realizaciones/{id}", enCurso.getId())).andExpect(status().isConflict());
  }

  @Test
  @WithMockUser(username = "anacon")
  void historial_devuelveSoloLasPropiasPaginadas() throws Exception {
    mockMvc
        .perform(get("/api/realizaciones").param("size", "1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.length()").value(1))
        .andExpect(jsonPath("$.content[0].testNombre").value("Test consulta"))
        .andExpect(jsonPath("$.page.totalElements").value(2))
        .andExpect(jsonPath("$.page.totalPages").value(2));
  }

  /** T-52: «Tests realizados» cuenta solo las FINALIZADA; las EN_CURSO no suman. */
  @Test
  @WithMockUser(username = "anacon")
  void historial_filtraPorEstado_yCuentaSoloLasFinalizadas() throws Exception {
    finalizarComoAna();
    mockMvc
        .perform(get("/api/realizaciones").param("estado", "FINALIZADA").param("size", "1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page.totalElements").value(1))
        .andExpect(jsonPath("$.content[0].estado").value("FINALIZADA"));
    mockMvc
        .perform(get("/api/realizaciones").param("estado", "EN_CURSO"))
        .andExpect(jsonPath("$.page.totalElements").value(1))
        .andExpect(jsonPath("$.content[0].estado").value("EN_CURSO"));
    mockMvc
        .perform(get("/api/realizaciones"))
        .andExpect(jsonPath("$.page.totalElements").value(2));
  }

  @Test
  @WithMockUser(username = "otrocon")
  void historialDeOtroUsuario_estaVacio() throws Exception {
    mockMvc
        .perform(get("/api/realizaciones"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page.totalElements").value(0));
  }

  @Test
  void sinAutenticar_devuelve401() throws Exception {
    mockMvc.perform(get("/api/realizaciones")).andExpect(status().isUnauthorized());
  }

  private void finalizarComoAnaAutenticada() throws Exception {
    // Finaliza directamente en BD para que el detalle exista y solo falle por pertenencia.
    finalizada.setEstado(com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion.FINALIZADA);
    realizacionRepository.saveAndFlush(finalizada);
  }

  private Pregunta pregunta(String enunciado, Usuario autor, boolean... correctas) {
    Pregunta p = new Pregunta(enunciado, autor);
    for (int i = 0; i < correctas.length; i++) {
      p.agregarRespuesta("Opción " + i, correctas[i], i + 1);
    }
    return preguntaRepository.save(p);
  }
}

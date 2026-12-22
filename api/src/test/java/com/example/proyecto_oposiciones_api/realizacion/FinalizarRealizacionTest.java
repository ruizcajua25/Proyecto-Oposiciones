package com.example.proyecto_oposiciones_api.realizacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.pregunta.domain.Respuesta;
import com.example.proyecto_oposiciones_api.pregunta.repository.PreguntaRepository;
import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.domain.RealizacionTest;
import com.example.proyecto_oposiciones_api.realizacion.domain.RespuestaRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.repository.RealizacionTestRepository;
import com.example.proyecto_oposiciones_api.test.repository.TestRepository;
import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class FinalizarRealizacionTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private UsuarioRepository usuarioRepository;
  @Autowired private PreguntaRepository preguntaRepository;
  @Autowired private TestRepository testRepository;
  @Autowired private RealizacionTestRepository realizacionRepository;

  private Pregunta unica; // 1 correcta (A), vale 2
  private Pregunta multiple; // 2 correctas (A, B), vale 3
  private Pregunta enBlanco; // 1 correcta (A), vale 1
  private RealizacionTest realizacion;

  @BeforeEach
  void setUp() {
    Usuario admin = usuarioRepository.save(new Usuario("adminfin", "adminfin@test.com", "123456", Rol.ADMIN));
    Usuario ana = usuarioRepository.save(new Usuario("anafin", "anafin@test.com", "123456", Rol.USER));
    usuarioRepository.save(new Usuario("otrofin", "otrofin@test.com", "123456", Rol.USER));

    unica = pregunta("Única", admin, new boolean[] {true, false, false});
    multiple = pregunta("Múltiple", admin, new boolean[] {true, true, false, false});
    enBlanco = pregunta("En blanco", admin, new boolean[] {true, false});

    com.example.proyecto_oposiciones_api.test.domain.Test test =
        new com.example.proyecto_oposiciones_api.test.domain.Test("Test de corrección", null, admin);
    test.agregarPregunta(unica, new BigDecimal("2.00"), 1);
    test.agregarPregunta(multiple, new BigDecimal("3.00"), 2);
    test.agregarPregunta(enBlanco, new BigDecimal("1.00"), 3);
    testRepository.save(test);

    realizacion = realizacionRepository.save(new RealizacionTest(ana, test));
  }

  @Test
  @WithMockUser(username = "anafin")
  void todoCorrecto_sumaLaPuntuacionMaxima() throws Exception {
    finalizar(realizacion.getId(), envio(sel(unica, 0), sel(multiple, 0, 1), sel(enBlanco, 0)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.estado").value("FINALIZADA"))
        .andExpect(jsonPath("$.puntuacionObtenida").value(6.0))
        .andExpect(jsonPath("$.puntuacionMaxima").value(6.0));
  }

  @Test
  @WithMockUser(username = "anafin")
  void respuestaUnica_acertadaPuntuaYFalladaNo() throws Exception {
    finalizar(realizacion.getId(), envio(sel(unica, 1), sel(multiple, 0, 1), sel(enBlanco, 0)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.puntuacionObtenida").value(4.0))
        .andExpect(jsonPath("$.preguntas[0].correcta").value(false))
        .andExpect(jsonPath("$.preguntas[0].puntuacionObtenida").value(0.0))
        .andExpect(jsonPath("$.preguntas[1].correcta").value(true))
        .andExpect(jsonPath("$.preguntas[1].puntuacionObtenida").value(3.0));
  }

  @Test
  @WithMockUser(username = "anafin")
  void respuestaMultiple_parcialOConDeMasPuntuaCero() throws Exception {
    // Parcial: solo A de {A, B}
    finalizar(realizacion.getId(), envio(sel(multiple, 0)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.preguntas[1].correcta").value(false))
        .andExpect(jsonPath("$.preguntas[1].puntuacionObtenida").value(0.0))
        .andExpect(jsonPath("$.puntuacionObtenida").value(0.0));
  }

  @Test
  @WithMockUser(username = "anafin")
  void respuestaMultiple_conRespuestaDeMasPuntuaCero() throws Exception {
    // A y B correctas, más C incorrecta
    finalizar(realizacion.getId(), envio(sel(multiple, 0, 1, 2)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.preguntas[1].correcta").value(false))
        .andExpect(jsonPath("$.preguntas[1].puntuacionObtenida").value(0.0));
  }

  @Test
  @WithMockUser(username = "anafin")
  void sinResponder_puntuaCeroYSeRegistraUnaFilaPorPregunta() throws Exception {
    finalizar(realizacion.getId(), envio(sel(unica, 0)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.puntuacionObtenida").value(2.0))
        .andExpect(jsonPath("$.preguntas.length()").value(3));

    RealizacionTest guardada = realizacionRepository.findById(realizacion.getId()).orElseThrow();
    Map<Long, RespuestaRealizacion> porPregunta =
        guardada.getRespuestas().stream()
            .collect(Collectors.toMap(rr -> rr.getPregunta().getId(), rr -> rr));
    assertThat(porPregunta).hasSize(3);
    RespuestaRealizacion sinResponder = porPregunta.get(multiple.getId());
    assertThat(sinResponder.getPuntuacionObtenida()).isEqualByComparingTo("0");
    assertThat(sinResponder.isCorrecta()).isFalse();
    assertThat(sinResponder.getRespuestasSeleccionadas()).isEmpty();
  }

  @Test
  @WithMockUser(username = "anafin")
  void lasPuntuacionesQuedanGuardadas() throws Exception {
    finalizar(realizacion.getId(), envio(sel(unica, 0), sel(multiple, 0, 1)))
        .andExpect(status().isOk());

    RealizacionTest guardada = realizacionRepository.findById(realizacion.getId()).orElseThrow();
    assertThat(guardada.getEstado()).isEqualTo(EstadoRealizacion.FINALIZADA);
    assertThat(guardada.getFechaFin()).isNotNull();
    assertThat(guardada.getPuntuacionObtenida()).isEqualByComparingTo("5.00");
    assertThat(guardada.getPuntuacionMaxima()).isEqualByComparingTo("6.00");
    RespuestaRealizacion rrMultiple =
        guardada.getRespuestas().stream()
            .filter(rr -> rr.getPregunta().getId().equals(multiple.getId()))
            .findFirst()
            .orElseThrow();
    assertThat(rrMultiple.isCorrecta()).isTrue();
    assertThat(rrMultiple.getPuntuacionObtenida()).isEqualByComparingTo("3.00");
    assertThat(rrMultiple.getRespuestasSeleccionadas()).hasSize(2);
  }

  @Test
  @WithMockUser(username = "anafin")
  void finalizarDosVeces_devuelve409() throws Exception {
    finalizar(realizacion.getId(), envio()).andExpect(status().isOk());
    finalizar(realizacion.getId(), envio(sel(unica, 0))).andExpect(status().isConflict());
  }

  @Test
  @WithMockUser(username = "otrofin")
  void finalizarRealizacionAjena_devuelve404YNoLaModifica() throws Exception {
    finalizar(realizacion.getId(), envio(sel(unica, 0))).andExpect(status().isNotFound());
    assertThat(realizacionRepository.findById(realizacion.getId()).orElseThrow().getEstado())
        .isEqualTo(EstadoRealizacion.EN_CURSO);
  }

  @Test
  @WithMockUser(username = "anafin")
  void realizacionInexistente_devuelve404() throws Exception {
    finalizar(999_999L, envio()).andExpect(status().isNotFound());
  }

  @Test
  @WithMockUser(username = "anafin")
  void respuestaDeOtraPregunta_devuelve422() throws Exception {
    Long respuestaDeMultiple = multiple.getRespuestas().get(0).getId();
    String body =
        "{\"respuestas\":[{\"preguntaId\":%d,\"respuestaIds\":[%d]}]}"
            .formatted(unica.getId(), respuestaDeMultiple);
    mockMvc
        .perform(
            put("/api/realizaciones/{id}/finalizar", realizacion.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
        .andExpect(status().isUnprocessableContent());
  }

  @Test
  void sinAutenticar_devuelve401() throws Exception {
    finalizar(realizacion.getId(), envio()).andExpect(status().isUnauthorized());
  }

  // ---- helpers ----

  private ResultActions finalizar(Long id, String body) throws Exception {
    return mockMvc.perform(
        put("/api/realizaciones/{id}/finalizar", id)
            .contentType(MediaType.APPLICATION_JSON)
            .content(body));
  }

  private record Sel(Pregunta pregunta, int[] posiciones) {}

  private static Sel sel(Pregunta pregunta, int... posiciones) {
    return new Sel(pregunta, posiciones);
  }

  private static String envio(Sel... selecciones) {
    String items =
        java.util.Arrays.stream(selecciones)
            .map(
                s -> {
                  List<Respuesta> respuestas = s.pregunta().getRespuestas();
                  String ids =
                      java.util.Arrays.stream(s.posiciones())
                          .mapToObj(i -> String.valueOf(respuestas.get(i).getId()))
                          .collect(Collectors.joining(","));
                  return "{\"preguntaId\":%d,\"respuestaIds\":[%s]}".formatted(s.pregunta().getId(), ids);
                })
            .collect(Collectors.joining(","));
    return "{\"respuestas\":[" + items + "]}";
  }

  private Pregunta pregunta(String enunciado, Usuario autor, boolean[] correctas) {
    Pregunta p = new Pregunta(enunciado, autor);
    for (int i = 0; i < correctas.length; i++) {
      p.agregarRespuesta("Opción " + i, correctas[i], i + 1);
    }
    return preguntaRepository.save(p);
  }
}

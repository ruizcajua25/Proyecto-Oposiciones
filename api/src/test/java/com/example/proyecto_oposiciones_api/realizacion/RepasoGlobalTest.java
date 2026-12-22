// [T-64] FICHERO NUEVO COMPLETO
package com.example.proyecto_oposiciones_api.realizacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.pregunta.repository.PreguntaRepository;
import com.example.proyecto_oposiciones_api.test.repository.TestRepository;
import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/** T-64: repaso global. Cada test usa su propio usuario para no depender de los demás. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class RepasoGlobalTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private UsuarioRepository usuarioRepository;
  @Autowired private PreguntaRepository preguntaRepository;
  @Autowired private TestRepository testRepository;

  @Test
  void cada_pregunta_fallada_o_en_blanco_aparece_una_sola_vez() throws Exception {
    Usuario autor = alta("t64dedup");
    Pregunta fallada = pregunta("Fallada dos veces", autor);
    Pregunta blanca = pregunta("En blanco", autor);
    Pregunta acertada = pregunta("Acertada", autor);
    realizar("t64dedup", crearTest(autor, fallada, blanca, acertada),
        marca(fallada, 1), marca(acertada, 0));
    realizar("t64dedup", crearTest(autor, fallada), marca(fallada, 1));

    mockMvc.perform(como("t64dedup", get("/api/realizaciones/repaso")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.preguntas[*].id",
            contains(fallada.getId().intValue(), blanca.getId().intValue())))
        .andExpect(jsonPath("$..correcta").isEmpty());
  }

  @Test
  void excluye_las_preguntas_de_tests_no_publicados() throws Exception {
    Usuario autor = alta("t64borrador");
    Pregunta visible = pregunta("Publicada", autor);
    Pregunta oculta = pregunta("Despublicada", autor);
    realizar("t64borrador", crearTest(autor, visible));
    long retirado = crearTest(autor, oculta);
    realizar("t64borrador", retirado);
    var test = testRepository.findById(retirado).orElseThrow();
    test.setActivo(false);
    testRepository.save(test);

    mockMvc.perform(como("t64borrador", get("/api/realizaciones/repaso")))
        .andExpect(jsonPath("$.preguntas[*].id", contains(visible.getId().intValue())));
    mockMvc.perform(como("t64borrador", corregir(marca(oculta, 0))))
        .andExpect(status().is4xxClientError());
  }

  @Test
  void sin_falladas_devuelve_una_lista_vacia() throws Exception {
    Usuario autor = alta("t64vacio");
    Pregunta p = pregunta("Siempre bien", autor);
    realizar("t64vacio", crearTest(autor, p), marca(p, 0));

    mockMvc.perform(como("t64vacio", get("/api/realizaciones/repaso")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.preguntas").isEmpty());
  }

  @Test
  void repasar_no_altera_historial_ni_estadisticas() throws Exception {
    Usuario autor = alta("t64stats");
    Pregunta p = pregunta("Repasada", autor);
    realizar("t64stats", crearTest(autor, p), marca(p, 1));
    String historial = leer("t64stats", "/api/realizaciones");
    String estadisticas = leer("t64stats", "/api/estadisticas");

    leer("t64stats", "/api/realizaciones/repaso");
    mockMvc.perform(como("t64stats", corregir(marca(p, 0))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.aciertos").value(1));

    assertThat(leer("t64stats", "/api/realizaciones")).isEqualTo(historial);
    assertThat(leer("t64stats", "/api/estadisticas")).isEqualTo(estadisticas);
  }

  /** Crea el USER que repasa y devuelve un ADMIN autor. */
  private Usuario alta(String username) {
    usuarioRepository.save(new Usuario(username, username + "@test.com", "123456", Rol.USER));
    return usuarioRepository.save(
        new Usuario(username + "-a", username + "-a@test.com", "123456", Rol.ADMIN));
  }

  /** La primera respuesta es la correcta. */
  private Pregunta pregunta(String enunciado, Usuario autor) {
    Pregunta p = new Pregunta(enunciado, autor);
    p.agregarRespuesta("Correcta", true, 1);
    p.agregarRespuesta("Incorrecta", false, 2);
    return preguntaRepository.save(p);
  }

  private long crearTest(Usuario autor, Pregunta... preguntas) {
    var test = new com.example.proyecto_oposiciones_api.test.domain.Test("Test T-64", null, autor);
    for (int i = 0; i < preguntas.length; i++) {
      test.agregarPregunta(preguntas[i], BigDecimal.ONE, i + 1);
    }
    return testRepository.save(test).getId();
  }

  private static String marca(Pregunta p, int opcion) {
    return "{\"preguntaId\":%d,\"respuestaIds\":[%d]}"
        .formatted(p.getId(), p.getRespuestas().get(opcion).getId());
  }

  private void realizar(String username, long testId, String... marcas) throws Exception {
    String inicio = mockMvc
        .perform(como(username, post("/api/tests/{id}/realizaciones", testId)))
        .andExpect(status().is2xxSuccessful())
        .andReturn().getResponse().getContentAsString();
    long id = ((Number) JsonPath.read(inicio, "$.id")).longValue();
    mockMvc.perform(como(username, put("/api/realizaciones/{id}/finalizar", id)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"respuestas\":[" + String.join(",", marcas) + "]}")))
        .andExpect(status().isOk());
  }

  private static MockHttpServletRequestBuilder corregir(String marca) {
    return post("/api/realizaciones/repaso/corregir")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"respuestas\":[" + marca + "]}");
  }

  private static MockHttpServletRequestBuilder como(String username, MockHttpServletRequestBuilder r) {
    return r.with(user(username));
  }

  private String leer(String username, String url) throws Exception {
    return mockMvc.perform(como(username, get(url)))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();
  }
}

package com.example.proyecto_oposiciones_api.realizacion;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.pregunta.repository.PreguntaRepository;
import com.example.proyecto_oposiciones_api.realizacion.repository.RealizacionTestRepository;
import com.example.proyecto_oposiciones_api.test.repository.TestRepository;
import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * T-51: el flujo completo iniciar → entregar → historial, cada paso en su propia petición y sin
 * transacción de test que oculte lo que se confirma o no en base de datos.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class HistorialTrasEntregarTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private UsuarioRepository usuarioRepository;
  @Autowired private PreguntaRepository preguntaRepository;
  @Autowired private TestRepository testRepository;
  @Autowired private RealizacionTestRepository realizacionRepository;

  /** Este test confirma datos de verdad: se borran al acabar para no contaminar a los demás. */
  @AfterEach
  void limpiar() {
    realizacionRepository.deleteAll();
    testRepository.findAll().stream()
        .filter(t -> "Test T-51".equals(t.getNombre()))
        .forEach(testRepository::delete);
    preguntaRepository.findAll().stream()
        .filter(p -> "Pregunta T-51".equals(p.getEnunciado()))
        .forEach(preguntaRepository::delete);
    usuarioRepository.findAll().stream()
        .filter(u -> u.getUsername().startsWith("t51"))
        .forEach(usuarioRepository::delete);
  }

  @Test
  @WithMockUser(username = "t51user")
  void tras_entregar_el_test_aparece_en_el_historial_con_estado_y_puntuacion() throws Exception {
    Usuario autor = usuarioRepository.save(new Usuario("t51admin", "t51admin@test.com", "123456", Rol.ADMIN));
    usuarioRepository.save(new Usuario("t51user", "t51user@test.com", "123456", Rol.USER));
    Pregunta p = new Pregunta("Pregunta T-51", autor);
    p.agregarRespuesta("Correcta", true, 1);
    p.agregarRespuesta("Incorrecta", false, 2);
    p = preguntaRepository.save(p);
    var test = new com.example.proyecto_oposiciones_api.test.domain.Test("Test T-51", null, autor);
    test.agregarPregunta(p, new BigDecimal("2.00"), 1);
    test = testRepository.save(test);

    String inicio =
        mockMvc
            .perform(post("/api/tests/{id}/realizaciones", test.getId()))
            .andExpect(status().is2xxSuccessful())
            .andReturn()
            .getResponse()
            .getContentAsString();
    long realizacionId = ((Number) com.jayway.jsonpath.JsonPath.read(inicio, "$.id")).longValue();
    long correcta = ((Number) com.jayway.jsonpath.JsonPath.read(inicio, "$.preguntas[0].opciones[0].id")).longValue();
    long otra = ((Number) com.jayway.jsonpath.JsonPath.read(inicio, "$.preguntas[0].opciones[1].id")).longValue();
    long elegida = p.getRespuestas().get(0).getId() == correcta ? correcta : otra;

    mockMvc
        .perform(
            put("/api/realizaciones/{id}/finalizar", realizacionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"respuestas\":[{\"preguntaId\":%d,\"respuestaIds\":[%d]}]}"
                        .formatted(p.getId(), elegida)))
        .andExpect(status().isOk());

    mockMvc
        .perform(get("/api/realizaciones").param("page", "0").param("size", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.page.totalElements").value(1))
        .andExpect(jsonPath("$.content[0].id").value(realizacionId))
        .andExpect(jsonPath("$.content[0].estado").value("FINALIZADA"))
        .andExpect(jsonPath("$.content[0].puntuacionMaxima").value(2.0))
        .andExpect(jsonPath("$.content[0].puntuacionObtenida").isNumber());
  }
}

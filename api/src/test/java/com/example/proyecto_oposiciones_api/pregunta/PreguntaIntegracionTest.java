package com.example.proyecto_oposiciones_api.pregunta;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.pregunta.domain.Respuesta;
import com.example.proyecto_oposiciones_api.pregunta.repository.PreguntaRepository;
import com.example.proyecto_oposiciones_api.realizacion.domain.RealizacionTest;
import com.example.proyecto_oposiciones_api.realizacion.repository.RealizacionTestRepository;
import com.example.proyecto_oposiciones_api.test.domain.Test;
import com.example.proyecto_oposiciones_api.test.repository.TestRepository;
import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** /api/preguntas contra la BD real (H2), sin repositorios simulados. */
@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
@WithMockUser(username = "admin-preguntas", roles = "ADMIN")
class PreguntaIntegracionTest {

    private static final String URL = "/api/preguntas";

    @Autowired MockMvc mockMvc;
    @Autowired PreguntaRepository preguntaRepository;
    @Autowired TestRepository testRepository;
    @Autowired RealizacionTestRepository realizacionTestRepository;
    @Autowired UsuarioRepository usuarioRepository;
    @Autowired EntityManager entityManager;

    private Usuario admin;

    @BeforeEach
    void crearAdmin() {
        admin = usuarioRepository.saveAndFlush(
                new Usuario("admin-preguntas", "admin-preguntas@mail.com", "x", Rol.ADMIN));
    }

    @org.junit.jupiter.api.Test
    @WithMockUser(username = "alumno", roles = "USER")
    void userRecibe403() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isForbidden());
    }

    @org.junit.jupiter.api.Test
    void crearConUnaCorrectaDevuelve201ConLocation() throws Exception {
        enviarAlta(cuerpo("Capital de España", r(null, "Madrid", true), r(null, "Sevilla", false)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.respuestas[0].id").isNumber());
    }

    @org.junit.jupiter.api.Test
    void crearConVariasCorrectasDevuelve201() throws Exception {
        enviarAlta(cuerpo("Números pares", r(null, "2", true), r(null, "4", true), r(null, "5", false)))
                .andExpect(status().isCreated());
    }

    @org.junit.jupiter.api.Test
    void crearConTodasCorrectasDevuelve201() throws Exception {
        enviarAlta(cuerpo("Todas correctas", r(null, "a", true), r(null, "b", true)))
                .andExpect(status().isCreated());
    }

    @org.junit.jupiter.api.Test
    void actualizarSinCorrectasDevuelve422() throws Exception {
        Pregunta pregunta = guardarPregunta("Original");
        Long id = pregunta.getRespuestas().get(0).getId();
        limpiar();

        enviarCambio(pregunta.getId(), cuerpo("Editada", r(id, "A", false), r(null, "B", false)))
                .andExpect(status().is(422));
    }

    @org.junit.jupiter.api.Test
    void crearSinCorrectasDevuelve422() throws Exception {
        enviarAlta(cuerpo("Sin correctas", r(null, "a", false), r(null, "b", false)))
                .andExpect(status().is(422));
    }

    @org.junit.jupiter.api.Test
    void crearConDatosInvalidosDevuelve400() throws Exception {
        enviarAlta(cuerpo(" ", r(null, "a", true), r(null, "b", false)))
                .andExpect(status().isBadRequest());
        enviarAlta(cuerpo("Una sola respuesta", r(null, "a", true)))
                .andExpect(status().isBadRequest());
        enviarAlta(cuerpo("Respuestas nulas", "null", "null"))
                .andExpect(status().isBadRequest());
    }

    @org.junit.jupiter.api.Test
    void inexistenteDevuelve404() throws Exception {
        mockMvc.perform(get(URL + "/999999")).andExpect(status().isNotFound());
        mockMvc.perform(delete(URL + "/999999")).andExpect(status().isNotFound());
        enviarCambio(999999L, cuerpo("x", r(null, "a", true), r(null, "b", false)))
                .andExpect(status().isNotFound());
    }

    @org.junit.jupiter.api.Test
    void actualizarModificaAnadeYElimina() throws Exception {
        Pregunta pregunta = guardarPregunta("Original");
        Long mantenida = pregunta.getRespuestas().get(0).getId();
        limpiar();

        enviarCambio(pregunta.getId(),
                cuerpo("Editada", r(mantenida, "A editada", true), r(null, "C", true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enunciado").value("Editada"))
                .andExpect(jsonPath("$.respuestas.length()").value(2))
                .andExpect(jsonPath("$.respuestas[1].id").isNumber());

        limpiar();
        Pregunta guardada = preguntaRepository.findWithDetalleById(pregunta.getId()).orElseThrow();
        assertThat(guardada.getRespuestas())
                .extracting(Respuesta::getTexto)
                .containsExactly("A editada", "C");
    }

    @org.junit.jupiter.api.Test
    void actualizarConIdRepetidoOAjenoDevuelve422() throws Exception {
        Pregunta pregunta = guardarPregunta("Una");
        Long propia = pregunta.getRespuestas().get(0).getId();
        Long ajena = guardarPregunta("Otra").getRespuestas().get(0).getId();
        limpiar();

        enviarCambio(pregunta.getId(), cuerpo("x", r(propia, "a", true), r(propia, "b", false)))
                .andExpect(status().is(422));
        enviarCambio(pregunta.getId(), cuerpo("x", r(ajena, "a", true), r(null, "b", false)))
                .andExpect(status().is(422));
    }

    @org.junit.jupiter.api.Test
    void eliminarPreguntaLibreDevuelve204() throws Exception {
        Long id = guardarPregunta("Borrable").getId();
        limpiar();

        mockMvc.perform(delete(URL + "/" + id)).andExpect(status().isNoContent());

        limpiar();
        assertThat(preguntaRepository.existsById(id)).isFalse();
    }

    @org.junit.jupiter.api.Test
    void eliminarPreguntaUsadaEnTestDevuelve409() throws Exception {
        Pregunta pregunta = guardarPregunta("En un test");
        guardarTestCon(pregunta);
        limpiar();

        mockMvc.perform(delete(URL + "/" + pregunta.getId())).andExpect(status().isConflict());
    }

    @org.junit.jupiter.api.Test
    void eliminarRespuestaYaSeleccionadaDevuelve409() throws Exception {
        Pregunta pregunta = guardarPregunta("Respondida");
        Respuesta primera = pregunta.getRespuestas().get(0);
        Respuesta marcada = pregunta.getRespuestas().get(1);
        RealizacionTest realizacion = new RealizacionTest(admin, guardarTestCon(pregunta));
        realizacion.agregarRespuesta(pregunta, false, BigDecimal.ZERO)
                .agregarRespuestaSeleccionada(marcada);
        realizacionTestRepository.saveAndFlush(realizacion);
        limpiar();

        enviarCambio(pregunta.getId(),
                cuerpo("x", r(primera.getId(), "A", true), r(null, "C", false)))
                .andExpect(status().isConflict());
    }

    @org.junit.jupiter.api.Test
    void listarFiltraPorTextoSinNMasUno() throws Exception {
        guardarPregunta("Zzfiltro uno");
        guardarPregunta("Zzfiltro dos");
        guardarPregunta("Zzfiltro tres");
        limpiar();
        Statistics estadisticas = entityManager.getEntityManagerFactory()
                .unwrap(SessionFactory.class).getStatistics();
        estadisticas.clear();

        mockMvc.perform(get(URL).param("texto", "zzFILTRO").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].respuestas.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3));

        // página + recuento + respuestas + tests asociados
        assertThat(estadisticas.getPrepareStatementCount()).isLessThanOrEqualTo(4);
    }

    @org.junit.jupiter.api.Test
    void listarIndicaEnCuantosTestsEstaCadaPregunta() throws Exception {
        Pregunta libre = guardarPregunta("Zzasoc libre");
        Pregunta usada = guardarPregunta("Zzasoc usada");
        guardarTestCon(usada);
        limpiar();

        mockMvc.perform(get(URL).param("texto", "zzasoc").param("sort", "id"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(libre.getId()))
                .andExpect(jsonPath("$.content[0].numeroTests").value(0))
                .andExpect(jsonPath("$.content[0].tests.length()").value(0))
                .andExpect(jsonPath("$.content[1].numeroTests").value(1))
                .andExpect(jsonPath("$.content[1].tests[0].nombre").value("Test de prueba"));
    }

    @org.junit.jupiter.api.Test
    void listarOrdenaPorNumeroDeTestsAsociados() throws Exception {
        Pregunta ninguno = guardarPregunta("Zzorden ninguno");
        Pregunta dos = guardarPregunta("Zzorden dos");
        Pregunta uno = guardarPregunta("Zzorden uno");
        guardarTestCon(dos);
        guardarTestCon(dos);
        guardarTestCon(uno);
        limpiar();

        mockMvc.perform(get(URL).param("texto", "zzorden").param("sort", "numeroTests,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(dos.getId()))
                .andExpect(jsonPath("$.content[1].id").value(uno.getId()))
                .andExpect(jsonPath("$.content[2].id").value(ninguno.getId()))
                .andExpect(jsonPath("$.totalElements").value(3));

        mockMvc.perform(get(URL).param("texto", "zzorden").param("sort", "numeroTests,asc").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(ninguno.getId()))
                .andExpect(jsonPath("$.content[1].id").value(uno.getId()))
                .andExpect(jsonPath("$.totalElements").value(3));
    }

    @org.junit.jupiter.api.Test
    void listarFiltraPorRangoDeFechas() throws Exception {
        guardarPregunta("Zzfecha uno");
        limpiar();
        String hoy = java.time.LocalDate.now(java.time.ZoneOffset.UTC).toString();
        String manana = java.time.LocalDate.now(java.time.ZoneOffset.UTC).plusDays(1).toString();
        String ayer = java.time.LocalDate.now(java.time.ZoneOffset.UTC).minusDays(1).toString();

        // Ambos extremos son inclusivos
        mockMvc.perform(get(URL).param("texto", "zzfecha").param("desde", hoy).param("hasta", hoy))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
        mockMvc.perform(get(URL).param("texto", "zzfecha").param("desde", manana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
        mockMvc.perform(get(URL).param("texto", "zzfecha").param("hasta", ayer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @org.junit.jupiter.api.Test
    void listarConFechaDesdePosteriorAHastaDevuelve422() throws Exception {
        mockMvc.perform(get(URL).param("desde", "2026-12-20").param("hasta", "2026-12-01"))
                .andExpect(status().isUnprocessableEntity());
    }

    @org.junit.jupiter.api.Test
    void listarConFechaMalFormadaDevuelve400() throws Exception {
        mockMvc.perform(get(URL).param("desde", "ayer"))
                .andExpect(status().isBadRequest());
    }

    // ---------- Utilidades ----------

    private Pregunta guardarPregunta(String enunciado) {
        Pregunta pregunta = new Pregunta(enunciado, admin);
        pregunta.agregarRespuesta("A", true, 1);
        pregunta.agregarRespuesta("B", false, 2);
        return preguntaRepository.saveAndFlush(pregunta);
    }

    private Test guardarTestCon(Pregunta pregunta) {
        Test test = new Test("Test de prueba", null, admin);
        test.agregarPregunta(pregunta, BigDecimal.ONE, 1);
        return testRepository.saveAndFlush(test);
    }

    /** Vacía el contexto de persistencia para que la petición lea de la BD, como en producción. */
    private void limpiar() {
        entityManager.flush();
        entityManager.clear();
    }

    private ResultActions enviarAlta(String json) throws Exception {
        return mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions enviarCambio(Long id, String json) throws Exception {
        return mockMvc.perform(put(URL + "/" + id).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static String cuerpo(String enunciado, String... respuestas) {
        return "{\"enunciado\":\"" + enunciado + "\",\"respuestas\":["
                + String.join(",", respuestas) + "]}";
    }

    private static String r(Long id, String texto, boolean correcta) {
        return "{\"id\":" + id + ",\"texto\":\"" + texto + "\",\"correcta\":" + correcta + "}";
    }
}

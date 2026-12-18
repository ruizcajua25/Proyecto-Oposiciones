package com.example.proyecto_oposiciones_api.estadistica;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.proyecto_oposiciones_api.etiqueta.domain.Etiqueta;
import com.example.proyecto_oposiciones_api.etiqueta.repository.EtiquetaRepository;
import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.pregunta.domain.Respuesta;
import com.example.proyecto_oposiciones_api.pregunta.repository.PreguntaRepository;
import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.domain.RealizacionTest;
import com.example.proyecto_oposiciones_api.realizacion.repository.RealizacionTestRepository;
import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class EstadisticaTest {

  private static final String URL = "/api/estadisticas";

  @Autowired private MockMvc mockMvc;
  @Autowired private UsuarioRepository usuarios;
  @Autowired private PreguntaRepository preguntas;
  @Autowired private com.example.proyecto_oposiciones_api.test.repository.TestRepository tests;
  @Autowired private EtiquetaRepository etiquetas;
  @Autowired private RealizacionTestRepository realizaciones;

  private Usuario ana;
  private com.example.proyecto_oposiciones_api.test.domain.Test testConstitucion;
  private com.example.proyecto_oposiciones_api.test.domain.Test testAdministracion;
  private Pregunta p1;
  private Pregunta p2;
  private Pregunta p3;

  @BeforeEach
  void setUp() {
    Usuario admin = usuarios.save(new Usuario("est.admin", "est.admin@test.com", "123456", Rol.ADMIN));
    ana = usuarios.save(new Usuario("est.ana", "est.ana@test.com", "123456", Rol.USER));
    Usuario otro = usuarios.save(new Usuario("est.otro", "est.otro@test.com", "123456", Rol.USER));
    usuarios.save(new Usuario("est.nuevo", "est.nuevo@test.com", "123456", Rol.USER));

    Etiqueta constitucion = etiquetas.save(new Etiqueta("Constitución"));
    Etiqueta administracion = etiquetas.save(new Etiqueta("Administración"));

    p1 = pregunta("P1", admin, true, false); // correcta: A
    p2 = pregunta("P2", admin, true, false); // correcta: A
    p3 = pregunta("P3", admin, false, true); // correcta: B

    testConstitucion = new com.example.proyecto_oposiciones_api.test.domain.Test("Constitución", null, admin);
    testConstitucion.agregarEtiqueta(constitucion);
    testConstitucion.agregarPregunta(p1, new BigDecimal("1.00"), 1);
    testConstitucion.agregarPregunta(p2, new BigDecimal("1.00"), 2);
    tests.save(testConstitucion);

    testAdministracion = new com.example.proyecto_oposiciones_api.test.domain.Test("Procedimiento", null, admin);
    testAdministracion.agregarEtiqueta(administracion);
    testAdministracion.agregarPregunta(p3, new BigDecimal("1.00"), 1);
    tests.save(testAdministracion);

    Instant ahora = Instant.now();
    // Intento 1 (hace 2 días): P1 acertada, P2 fallada → 1 de 2
    RealizacionTest intento1 = new RealizacionTest(ana, testConstitucion);
    intento1 = realizaciones.save(intento1);
    acertar(intento1, p1, "A");
    fallar(intento1, p2, "B");
    cerrar(intento1, ahora.minus(2, ChronoUnit.DAYS));

    // Intento 2 (ayer): P3 sin responder → 0 de 1, cuenta como sin responder
    RealizacionTest intento2 = realizaciones.save(new RealizacionTest(ana, testAdministracion));
    sinResponder(intento2, p3);
    cerrar(intento2, ahora.minus(1, ChronoUnit.DAYS));

    // En curso: no debe contar
    realizaciones.save(new RealizacionTest(ana, testConstitucion));

    // Otro usuario: no debe contar para Ana
    RealizacionTest ajeno = realizaciones.save(new RealizacionTest(otro, testConstitucion));
    acertar(ajeno, p1, "A");
    acertar(ajeno, p2, "A");
    cerrar(ajeno, ahora.minus(3, ChronoUnit.DAYS));
  }

  @Test
  @WithMockUser(username = "est.ana")
  void calculaResumenSoloDeRealizacionesFinalizadasDelUsuario() throws Exception {
    mockMvc
        .perform(get(URL))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.resumen.intentosCompletados").value(2))
        .andExpect(jsonPath("$.resumen.preguntasTotales").value(3))
        .andExpect(jsonPath("$.resumen.aciertos").value(1))
        .andExpect(jsonPath("$.resumen.incorrectas").value(1))
        .andExpect(jsonPath("$.resumen.sinResponder").value(1))
        .andExpect(jsonPath("$.resumen.porcentajeAciertos").value(33.3));
  }

  @Test
  @WithMockUser(username = "est.ana")
  void evolucionEnOrdenCronologicoConSuPorcentajeYElUltimoIntento() throws Exception {
    mockMvc
        .perform(get(URL))
        .andExpect(jsonPath("$.evolucion.length()").value(2))
        .andExpect(jsonPath("$.evolucion[0].testNombre").value("Constitución"))
        .andExpect(jsonPath("$.evolucion[0].porcentaje").value(50.0))
        .andExpect(jsonPath("$.evolucion[1].testNombre").value("Procedimiento"))
        .andExpect(jsonPath("$.evolucion[1].porcentaje").value(0.0))
        .andExpect(jsonPath("$.ultimoIntento.testNombre").value("Procedimiento"))
        .andExpect(jsonPath("$.ultimoIntento.porcentaje").value(0.0));
  }

  @Test
  @WithMockUser(username = "est.ana")
  void mediaPorEtiquetaYRealizacionesPorTest() throws Exception {
    mockMvc
        .perform(get(URL))
        .andExpect(jsonPath("$.porEtiqueta.length()").value(2))
        .andExpect(jsonPath("$.porEtiqueta[0].nombre").value("Administración"))
        .andExpect(jsonPath("$.porEtiqueta[0].porcentajeAciertos").value(0.0))
        .andExpect(jsonPath("$.porEtiqueta[1].nombre").value("Constitución"))
        .andExpect(jsonPath("$.porEtiqueta[1].porcentajeAciertos").value(50.0))
        .andExpect(jsonPath("$.porTest.length()").value(2))
        .andExpect(jsonPath("$.porTest[1].realizaciones").value(1));
  }

  @Test
  @WithMockUser(username = "est.nuevo")
  void sinRealizacionesDevuelveEstadoVacio() throws Exception {
    mockMvc
        .perform(get(URL))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.resumen.intentosCompletados").value(0))
        .andExpect(jsonPath("$.resumen.porcentajeAciertos").doesNotExist())
        .andExpect(jsonPath("$.ultimoIntento").doesNotExist())
        .andExpect(jsonPath("$.evolucion.length()").value(0))
        .andExpect(jsonPath("$.porEtiqueta.length()").value(0))
        .andExpect(jsonPath("$.porTest.length()").value(0));
  }

  @Test
  void sinAutenticarDa401() throws Exception {
    mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
  }

  // ---- Datos de prueba ----

  private Pregunta pregunta(String enunciado, Usuario creador, boolean a, boolean b) {
    Pregunta p = new Pregunta(enunciado, creador);
    p.agregarRespuesta("A", a, 1);
    p.agregarRespuesta("B", b, 2);
    return preguntas.save(p);
  }

  private static Respuesta opcion(Pregunta p, String texto) {
    return p.getRespuestas().stream().filter(r -> r.getTexto().equals(texto)).findFirst().orElseThrow();
  }

  private static void acertar(RealizacionTest r, Pregunta p, String letra) {
    var rr = r.agregarRespuesta(p, true, BigDecimal.ONE);
    rr.agregarRespuestaSeleccionada(opcion(p, letra));
  }

  private static void fallar(RealizacionTest r, Pregunta p, String letra) {
    var rr = r.agregarRespuesta(p, false, BigDecimal.ZERO);
    rr.agregarRespuestaSeleccionada(opcion(p, letra));
  }

  private static void sinResponder(RealizacionTest r, Pregunta p) {
    r.agregarRespuesta(p, false, BigDecimal.ZERO);
  }

  private void cerrar(RealizacionTest r, Instant fin) {
    r.setEstado(EstadoRealizacion.FINALIZADA);
    r.setFechaFin(fin);
    realizaciones.save(r);
  }
}

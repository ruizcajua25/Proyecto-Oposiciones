package com.example.proyecto_oposiciones_api.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.proyecto_oposiciones_api.etiqueta.domain.Etiqueta;
import com.example.proyecto_oposiciones_api.etiqueta.repository.EtiquetaRepository;
import com.example.proyecto_oposiciones_api.realizacion.repository.RealizacionTestRepository;
import com.example.proyecto_oposiciones_api.test.domain.Test;
import com.example.proyecto_oposiciones_api.test.repository.TestRepository;
import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Permisos, filtros, paginación, borrado lógico y ausencia de N+1 en /api/tests. */
@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class TestControllerTest {

  private static final String URL = "/api/tests";
  private static final String ADMIN = "admin-tests";

  @Autowired MockMvc mockMvc;
  @Autowired TestRepository testRepository;
  @Autowired EtiquetaRepository etiquetaRepository;
  @Autowired UsuarioRepository usuarioRepository;
  @Autowired EntityManager entityManager;
  @Autowired RealizacionTestRepository realizacionTestRepository;
  private Usuario admin;

  @BeforeEach
  void crearAdmin() {
    realizacionTestRepository.deleteAll();
    testRepository.deleteAll();
    testRepository.flush();
    admin = usuarioRepository.saveAndFlush(new Usuario(ADMIN, "admin-tests@mail.com", "x", Rol.ADMIN));
  }

  private Etiqueta etiqueta(String nombre) {
    return etiquetaRepository.saveAndFlush(new Etiqueta(nombre));
  }

  private Test test(String nombre, Etiqueta... etiquetas) {
    Test t = new Test(nombre, null, admin);
    for (Etiqueta e : etiquetas) {
      t.agregarEtiqueta(e);
    }
    return testRepository.saveAndFlush(t);
  }

  private static String json(String nombre, String etiquetaIds) {
    return "{\"nombre\":\"" + nombre + "\",\"etiquetaIds\":[" + etiquetaIds + "]}";
  }

  // ---------- Seguridad ----------

  @org.junit.jupiter.api.Test
  void listarSinAutenticarDevuelve401() throws Exception {
    mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
  }

  @org.junit.jupiter.api.Test
  @WithMockUser(username = "alumno", roles = "USER")
  void userNoPuedeCrearEditarNiBorrar() throws Exception {
    Test t = test("Constitución básica");
    mockMvc
        .perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("Nuevo test", "")))
        .andExpect(status().isForbidden());
    mockMvc
        .perform(
            put(URL + "/" + t.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json("Otro nombre", "")))
        .andExpect(status().isForbidden());
    mockMvc.perform(delete(URL + "/" + t.getId())).andExpect(status().isForbidden());
  }

  // ---------- Alta ----------

  @org.junit.jupiter.api.Test
  @WithMockUser(username = ADMIN, roles = "ADMIN")
  void adminCreaTestConEtiquetas() throws Exception {
    Etiqueta facil = etiqueta("fácil");
    Etiqueta simulacro = etiqueta("simulacro");

    mockMvc
        .perform(
            post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json("  Test de prueba  ", facil.getId() + "," + simulacro.getId())))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.nombre").value("Test de prueba"))
        .andExpect(jsonPath("$.activo").value(true))
        .andExpect(jsonPath("$.creadoPor").value(ADMIN))
        .andExpect(jsonPath("$.etiquetas", hasSize(2)))
        .andExpect(jsonPath("$.numeroPreguntas").value(0));
  }

  @org.junit.jupiter.api.Test
  @WithMockUser(username = ADMIN, roles = "ADMIN")
  void altaInvalidaDevuelve400ConProblemDetail() throws Exception {
    mockMvc
        .perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("ab", "")))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.status").value(400));
  }

  @org.junit.jupiter.api.Test
  @WithMockUser(username = ADMIN, roles = "ADMIN")
  void altaConEtiquetaInexistenteDevuelve404() throws Exception {
    mockMvc
        .perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("Test válido", "999999")))
        .andExpect(status().isNotFound())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
  }

  // ---------- Edición ----------

  @org.junit.jupiter.api.Test
  @WithMockUser(username = ADMIN, roles = "ADMIN")
  void editarSustituyeLasEtiquetas() throws Exception {
    Etiqueta facil = etiqueta("fácil");
    Etiqueta dificil = etiqueta("difícil");
    Test t = test("Original", facil);
    entityManager.clear();

    mockMvc
        .perform(
            put(URL + "/" + t.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json("Renombrado", String.valueOf(dificil.getId()))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nombre").value("Renombrado"))
        .andExpect(jsonPath("$.etiquetas", hasSize(1)))
        .andExpect(jsonPath("$.etiquetas[0].nombre").value("difícil"))
        .andExpect(jsonPath("$.fechaModificacion").isNotEmpty());
  }

  @org.junit.jupiter.api.Test
  @WithMockUser(username = ADMIN, roles = "ADMIN")
  void editarInexistenteDevuelve404() throws Exception {
    mockMvc
        .perform(
            put(URL + "/999999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json("Cualquiera", "")))
        .andExpect(status().isNotFound());
  }

  // ---------- Borrado lógico ----------

  @org.junit.jupiter.api.Test
  @WithMockUser(username = ADMIN, roles = "ADMIN")
  void borrarMarcaInactivoYNoSeEliminaDeLaBD() throws Exception {
    Test t = test("A borrar");
    entityManager.clear();

    mockMvc.perform(delete(URL + "/" + t.getId())).andExpect(status().isNoContent());
    entityManager.flush();
    entityManager.clear();

    assertThat(testRepository.findById(t.getId())).get().extracting(Test::isActivo).isEqualTo(false);
    mockMvc
        .perform(get(URL + "/" + t.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.activo").value(false));
  }

  @org.junit.jupiter.api.Test
  @WithMockUser(username = "alumno", roles = "USER")
  void testInactivoNoApareceParaUser() throws Exception {
    test("Visible");
    Test oculto = test("Oculto");
    oculto.setActivo(false);
    testRepository.saveAndFlush(oculto);
    entityManager.clear();

    mockMvc
        .perform(get(URL).param("activo", "false")) // el USER no puede pedir inactivos
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[*].nombre", contains("Visible")));
    mockMvc.perform(get(URL + "/" + oculto.getId())).andExpect(status().isNotFound());
  }

  // ---------- Listado: filtros y paginación ----------

  @org.junit.jupiter.api.Test
  @WithMockUser(username = "alumno", roles = "USER")
  void filtraPorNombreSinDistinguirMayusculas() throws Exception {
    test("Derecho Constitucional");
    test("Derecho Administrativo");
    test("Informática");
    entityManager.clear();

    mockMvc
        .perform(get(URL).param("nombre", "DERECHO"))
        .andExpect(status().isOk())
        .andExpect(
            jsonPath(
                "$.content[*].nombre",
                contains("Derecho Administrativo", "Derecho Constitucional")))
        .andExpect(jsonPath("$.page.totalElements").value(2));
  }

  @org.junit.jupiter.api.Test
  @WithMockUser(username = "alumno", roles = "USER")
  void elComodinDeLikeSeTrataComoTextoLiteral() throws Exception {
    test("Test 100% real");
    test("Test cualquiera");
    entityManager.clear();

    mockMvc
        .perform(get(URL).param("nombre", "%"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content", hasSize(1)));
  }

  @org.junit.jupiter.api.Test
  @WithMockUser(username = "alumno", roles = "USER")
  void filtraPorEtiqueta() throws Exception {
    Etiqueta facil = etiqueta("fácil");
    Etiqueta medio = etiqueta("medio");
    test("Uno", facil);
    test("Dos", facil, medio);
    test("Tres", medio);
    entityManager.clear();

    mockMvc
        .perform(get(URL).param("etiquetaId", String.valueOf(facil.getId())))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[*].nombre", contains("Dos", "Uno")))
        // el filtro no recorta las etiquetas del propio test
        .andExpect(jsonPath("$.content[0].etiquetas", hasSize(2)))
        .andExpect(jsonPath("$.page.totalElements").value(2));
  }

  @org.junit.jupiter.api.Test
  @WithMockUser(username = ADMIN, roles = "ADMIN")
  void pagina() throws Exception {
    for (int i = 1; i <= 5; i++) {
      test("Test " + i);
    }
    entityManager.clear();

    mockMvc
        .perform(get(URL).param("size", "2").param("page", "1").param("sort", "nombre,asc"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[*].nombre", contains("Test 3", "Test 4")))
        .andExpect(jsonPath("$.page.size").value(2))
        .andExpect(jsonPath("$.page.number").value(1))
        .andExpect(jsonPath("$.page.totalElements").value(5))
        .andExpect(jsonPath("$.page.totalPages").value(3));
  }

  @org.junit.jupiter.api.Test
  @WithMockUser(username = ADMIN, roles = "ADMIN")
  void adminPuedeFiltrarPorActivo() throws Exception {
    test("Activo");
    Test inactivo = test("Inactivo");
    inactivo.setActivo(false);
    testRepository.saveAndFlush(inactivo);
    entityManager.clear();

    mockMvc.perform(get(URL)).andExpect(jsonPath("$.content", hasSize(2)));
    mockMvc
        .perform(get(URL).param("activo", "false"))
        .andExpect(jsonPath("$.content[*].nombre", containsInAnyOrder("Inactivo")));
  }

  // ---------- Estado (publicado / borrador) ----------

  @org.junit.jupiter.api.Test
  @WithMockUser(username = ADMIN, roles = "ADMIN")
  void altaPuedeCrearUnBorrador() throws Exception {
    mockMvc
        .perform(
            post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Un borrador\",\"activo\":false}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.activo").value(false));
  }

  @org.junit.jupiter.api.Test
  @WithMockUser(username = ADMIN, roles = "ADMIN")
  void editarCambiaElEstadoSoloSiSeIndica() throws Exception {
    Test t = test("Con estado");
    entityManager.clear();

    mockMvc
        .perform(
            put(URL + "/" + t.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Con estado\",\"activo\":false}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.activo").value(false));

    // sin el campo, el estado se conserva
    mockMvc
        .perform(
            put(URL + "/" + t.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Con estado v2\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.activo").value(false));

    mockMvc
        .perform(
            put(URL + "/" + t.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Con estado v2\",\"activo\":true}"))
        .andExpect(jsonPath("$.activo").value(true));
  }

  @org.junit.jupiter.api.Test
  @WithMockUser(username = ADMIN, roles = "ADMIN")
  void estadoCuentaPublicadosYBorradores() throws Exception {
    testRepository.deleteAll();
    test("Uno");
    test("Dos");
    Test borrador = test("Tres");
    borrador.setActivo(false);
    testRepository.saveAndFlush(borrador);
    entityManager.clear();

    mockMvc
        .perform(get(URL + "/estado"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.total").value(3))
        .andExpect(jsonPath("$.publicados").value(2))
        .andExpect(jsonPath("$.borradores").value(1));
  }

  @org.junit.jupiter.api.Test
  @WithMockUser(username = "alumno", roles = "USER")
  void userNoPuedeVerElRecuentoPorEstado() throws Exception {
    mockMvc.perform(get(URL + "/estado")).andExpect(status().isForbidden());
  }

  @org.junit.jupiter.api.Test
  @WithMockUser(username = "alumno", roles = "USER")
  void elListadoIncluyeLaFechaDeEdicion() throws Exception {
    test("Con fecha");
    entityManager.clear();

    mockMvc
        .perform(get(URL))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].fechaEdicion").isNotEmpty());
  }

  // ---------- Rendimiento ----------

  @org.junit.jupiter.api.Test
  @WithMockUser(username = "alumno", roles = "USER")
  void elListadoNoGeneraN1() throws Exception {
    Etiqueta a = etiqueta("a1");
    Etiqueta b = etiqueta("b1");
    SessionFactory sf = entityManager.getEntityManagerFactory().unwrap(SessionFactory.class);

    long conPocos = consultasDelListado(sf, 2, a, b);
    long conMuchos = consultasDelListado(sf, 10, a, b);

    assertThat(conMuchos).as("las consultas no dependen del nº de tests").isEqualTo(conPocos);
  }

  private long consultasDelListado(SessionFactory sf, int cuantos, Etiqueta a, Etiqueta b)
      throws Exception {
    testRepository.deleteAll();
    testRepository.flush();
    for (int i = 0; i < cuantos; i++) {
      test("Test " + i, a, b);
    }
    entityManager.clear();
    sf.getStatistics().clear();

    mockMvc
        .perform(get(URL).param("size", "50"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content", hasSize(cuantos)))
        .andExpect(jsonPath("$.content[0].etiquetas", hasSize(2)));
    return sf.getStatistics().getPrepareStatementCount();
  }
}

package com.example.proyecto_oposiciones_api.etiqueta;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Permisos por rol, unicidad sin distinguir mayúsculas y códigos HTTP de /api/etiquetas. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional // cada test se deshace al terminar
class EtiquetaControllerTest {

  private static final String URL = "/api/etiquetas";

  @Autowired MockMvc mockMvc;
  @Autowired EtiquetaRepository etiquetaRepository;

  private Etiqueta guardar(String nombre) {
    return etiquetaRepository.saveAndFlush(new Etiqueta(nombre));
  }

  private static String json(String nombre) {
    return "{\"nombre\":\"" + nombre + "\"}";
  }

  // ---------- Lectura ----------

  @Test
  void listarSinAutenticarDevuelve401() throws Exception {
    mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
  }

  @Test
  @WithMockUser(roles = "USER")
  void userPuedeListarOrdenadoSinDistinguirMayusculas() throws Exception {
    etiquetaRepository.deleteAll();
    guardar("medio");
    guardar("Fácil");
    guardar("difícil");

    mockMvc.perform(get(URL))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(3)))
        .andExpect(jsonPath("$[0].nombre").value("difícil"))
        .andExpect(jsonPath("$[1].nombre").value("Fácil"))
        .andExpect(jsonPath("$[2].nombre").value("medio"));
  }

  @Test
  @WithMockUser(roles = "USER")
  void userPuedeVerDetalle() throws Exception {
    Etiqueta e = guardar("simulacro");
    mockMvc.perform(get(URL + "/" + e.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(e.getId()))
        .andExpect(jsonPath("$.nombre").value("simulacro"));
  }

  @Test
  @WithMockUser(roles = "ADMIN")
  void detalleInexistenteDevuelve404ConProblemDetail() throws Exception {
    mockMvc.perform(get(URL + "/999999"))
        .andExpect(status().isNotFound())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.status").value(404));
  }

  // ---------- Escritura: permisos ----------

  @Test
  @WithMockUser(roles = "USER")
  void userNoPuedeCrearEditarNiBorrar() throws Exception {
    Etiqueta e = guardar("existente");

    mockMvc.perform(post(URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json("nueva")))
        .andExpect(status().isForbidden());
    mockMvc.perform(put(URL + "/" + e.getId()).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json("otra")))
        .andExpect(status().isForbidden());
    mockMvc.perform(delete(URL + "/" + e.getId()).with(csrf()))
        .andExpect(status().isForbidden());

    assertThat(etiquetaRepository.findById(e.getId()).orElseThrow().getNombre())
        .isEqualTo("existente");
  }

  @Test
  void escrituraSinAutenticarDevuelve401() throws Exception {
    mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("nueva")))
        .andExpect(status().isUnauthorized());
  }

  // ---------- Alta ----------

  @Test
  @WithMockUser(roles = "ADMIN")
  void adminCreaEtiquetaYRecortaEspacios() throws Exception {
    mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("   Test oficial  ")))
        .andExpect(status().isCreated())
        .andExpect(header().string("Location", matchesPattern(".*/api/etiquetas/\\d+")))
        .andExpect(jsonPath("$.nombre").value("Test oficial"));
  }

  @Test
  @WithMockUser(roles = "ADMIN")
  void crearDuplicadoIgnorandoMayusculasYEspaciosDevuelve409() throws Exception {
    guardar("Fácil");

    mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("  fÁCIL ")))
        .andExpect(status().isConflict())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.status").value(409))
        .andExpect(jsonPath("$.detail").value("Ya existe una etiqueta con el nombre 'fÁCIL'"));
  }

  @Test
  @WithMockUser(roles = "ADMIN")
  void crearConNombreInvalidoDevuelve400ConErroresPorCampo() throws Exception {
    mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("   ")))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.invalid-params[?(@.campo=='nombre')]").exists());

    mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("a")))
        .andExpect(status().isBadRequest());

    mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("x".repeat(31))))
        .andExpect(status().isBadRequest());
  }

  // ---------- Edición ----------

  @Test
  @WithMockUser(roles = "ADMIN")
  void adminEditaEtiqueta() throws Exception {
    Etiqueta e = guardar("facil");
    mockMvc.perform(put(URL + "/" + e.getId()).contentType(MediaType.APPLICATION_JSON).content(json("Muy fácil")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nombre").value("Muy fácil"));
  }

  @Test
  @WithMockUser(roles = "ADMIN")
  void editarSoloMayusculasDeLaPropiaEtiquetaEsValido() throws Exception {
    Etiqueta e = guardar("facil");
    mockMvc.perform(put(URL + "/" + e.getId()).contentType(MediaType.APPLICATION_JSON).content(json("FACIL")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nombre").value("FACIL"));
  }

  @Test
  @WithMockUser(roles = "ADMIN")
  void editarConNombreDeOtraEtiquetaDevuelve409() throws Exception {
    guardar("fácil");
    Etiqueta medio = guardar("medio");

    mockMvc.perform(put(URL + "/" + medio.getId()).contentType(MediaType.APPLICATION_JSON).content(json(" FÁCIL")))
        .andExpect(status().isConflict())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.status").value(409));
  }

  @Test
  @WithMockUser(roles = "ADMIN")
  void editarInexistenteDevuelve404() throws Exception {
    mockMvc.perform(put(URL + "/999999").contentType(MediaType.APPLICATION_JSON).content(json("loquesea")))
        .andExpect(status().isNotFound());
  }

  // ---------- Borrado ----------

  @Test
  @WithMockUser(roles = "ADMIN")
  void adminBorraEtiqueta() throws Exception {
    Etiqueta e = guardar("temporal");
    mockMvc.perform(delete(URL + "/" + e.getId())).andExpect(status().isNoContent());
    mockMvc.perform(get(URL + "/" + e.getId())).andExpect(status().isNotFound());
  }

  @Test
  @WithMockUser(roles = "ADMIN")
  void borrarInexistenteDevuelve404() throws Exception {
    mockMvc.perform(delete(URL + "/999999")).andExpect(status().isNotFound());
  }
}

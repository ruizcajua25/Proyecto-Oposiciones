package com.example.proyecto_oposiciones_api.pregunta;

import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.pregunta.domain.Respuesta;
import com.example.proyecto_oposiciones_api.pregunta.dto.PreguntaRequest;
import com.example.proyecto_oposiciones_api.pregunta.dto.RespuestaRequest;
import com.example.proyecto_oposiciones_api.pregunta.repository.PreguntaRepository;
import com.example.proyecto_oposiciones_api.realizacion.repository.RespuestaRealizacionRepository;
import com.example.proyecto_oposiciones_api.test.repository.TestPreguntaRepository;
import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
class PreguntaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PreguntaRepository preguntaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @MockitoBean
    private TestPreguntaRepository testPreguntaRepository;

    @MockitoBean
    private RespuestaRealizacionRepository respuestaRealizacionRepository;

    @BeforeEach
    void setUp() {
        if (usuarioRepository.findByUsernameIgnoreCase("admin").isEmpty()) {
            Usuario admin = new Usuario("admin", "admin@test.com", "123456", Rol.ADMIN);
            usuarioRepository.save(admin);
        }
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void listar_conUsuarioNoAdmin_devuelve403() throws Exception {
        mockMvc.perform(get("/api/preguntas"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void crearYObtenerPregunta_conAdmin_devuelve201Y200() throws Exception {
        PreguntaRequest request = new PreguntaRequest(
                "¿En qué año se aprobó la Constitución Española?",
                List.of(
                        new RespuestaRequest(null, "1978", true,1 ),
                        new RespuestaRequest(null, "1975", false, 2)
                )
        );

        String responseBody = mockMvc.perform(post("/api/preguntas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.enunciado").value("¿En qué año se aprobó la Constitución Española?"))
                .andExpect(jsonPath("$.respuestas.length()").value(2))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long idCreada = objectMapper.readTree(responseBody).get("id").asLong();

        mockMvc.perform(get("/api/preguntas/{id}", idCreada))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(idCreada));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void eliminarPregunta_asociadaATest_devuelve409() throws Exception {
        Pregunta pregunta = crearPreguntaEnBd();
        when(testPreguntaRepository.existsByPreguntaId(pregunta.getId())).thenReturn(true);

        mockMvc.perform(delete("/api/preguntas/{id}", pregunta.getId()))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void actualizarPregunta_eliminandoRespuestaConRealizaciones_devuelve409() throws Exception {
        Pregunta pregunta = crearPreguntaEnBd();
        Respuesta respuesta1 = pregunta.getRespuestas().get(0);
        Respuesta respuesta2 = pregunta.getRespuestas().get(1);

        // Simulamos que respuesta2 ya tiene respuestas de usuarios en un test realizado
        when(respuestaRealizacionRepository.existsByRespuestaId(respuesta2.getId())).thenReturn(true);

        // Intentamos editar dejando solo respuesta1 y añadiendo una nueva (eliminando respuesta2)
        PreguntaRequest updateRequest = new PreguntaRequest(
                pregunta.getEnunciado(),
                List.of(
                        new RespuestaRequest(respuesta1.getId(), "Opción A actualizada", true,1 ),
                        new RespuestaRequest(null, "Opción C nueva", false,2 )
                )
        );

        mockMvc.perform(put("/api/preguntas/{id}", pregunta.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isConflict());
    }

    private Pregunta crearPreguntaEnBd() throws Exception {
        PreguntaRequest request = new PreguntaRequest(
                "Pregunta de prueba",
                List.of(
                        new RespuestaRequest(null, "Opción A", true,1 ),
                        new RespuestaRequest(null, "Opción B", false, 2)
                )
        );

        String responseBody = mockMvc.perform(post("/api/preguntas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = objectMapper.readTree(responseBody).get("id").asLong();
        return preguntaRepository.findWithDetalleById(id).orElseThrow();
    }
}
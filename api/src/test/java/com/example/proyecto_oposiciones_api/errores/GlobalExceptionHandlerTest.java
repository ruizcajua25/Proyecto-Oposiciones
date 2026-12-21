package com.example.proyecto_oposiciones_api.errores;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser
class GlobalExceptionHandlerTest {

    private static final String BASE = "/api/test-errores";

    @Autowired
    MockMvc mockMvc;

    @Test
    void notFoundDevuelve404ProblemDetail() throws Exception {
        mockMvc.perform(get(BASE + "/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Test con id 99 no encontrado"));
    }

    @Test
    void conflictDevuelve409ProblemDetail() throws Exception {
        mockMvc.perform(get(BASE + "/conflict"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void reglaDeNegocioDevuelve422ProblemDetail() throws Exception {
        mockMvc.perform(get(BASE + "/business-rule"))
                .andExpect(status().is(422))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("No se puede borrar un test con realizaciones"));
    }

    @Test
    void validacionDevuelve400ConListaDeCampos() throws Exception {
        mockMvc.perform(post(BASE + "/validacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\": \"\", \"edad\": 0}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$['invalid-params'][*].campo", hasItems("nombre", "edad")));
    }

    @Test
    void accesoDenegadoDevuelve403SinDetallesInternos() throws Exception {
        mockMvc.perform(get(BASE + "/forbidden"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().string(not(containsString("detalle interno"))));
    }

    @Test
    @WithAnonymousUser
    void sinTokenDevuelve401ProblemDetail() throws Exception {
        mockMvc.perform(get(BASE + "/not-found"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void errorInesperadoDevuelve500SinExponerDetallesInternos() throws Exception {
        mockMvc.perform(get(BASE + "/error-interno"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().string(not(containsString("SELECT"))))
                .andExpect(content().string(not(containsString("IllegalStateException"))))
                .andExpect(content().string(not(containsString("com.example"))));
    }

    @Test
    void ordenacionPorPropiedadInexistenteDevuelve400() throws Exception {
        mockMvc.perform(get("/api/tests").param("sort", "zzz"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(content().string(not(containsString("com.example"))))
                .andExpect(content().string(not(containsString("zzz"))));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void ordenacionInvalidaEnPreguntasDevuelve400() throws Exception {
        mockMvc.perform(get("/api/preguntas").param("sort", "zzz"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void ordenacionValidaSigueFuncionando() throws Exception {
        mockMvc.perform(get("/api/tests").param("sort", "nombre,desc"))
                .andExpect(status().isOk());
    }
}

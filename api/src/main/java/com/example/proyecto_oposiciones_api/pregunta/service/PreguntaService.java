package com.example.proyecto_oposiciones_api.pregunta.service;

import com.example.proyecto_oposiciones_api.common.error.BusinessRuleException;
import com.example.proyecto_oposiciones_api.common.error.ConflictException;
import com.example.proyecto_oposiciones_api.common.error.NotFoundException;
import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.pregunta.domain.Respuesta;
import com.example.proyecto_oposiciones_api.pregunta.dto.PreguntaRequest;
import com.example.proyecto_oposiciones_api.pregunta.dto.PreguntaResponse;
import com.example.proyecto_oposiciones_api.pregunta.dto.RespuestaRequest;
import com.example.proyecto_oposiciones_api.pregunta.repository.PreguntaRepository;
import com.example.proyecto_oposiciones_api.realizacion.repository.RespuestaRealizacionRepository;
import com.example.proyecto_oposiciones_api.test.repository.TestPreguntaRepository;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PreguntaService {
    private final PreguntaRepository preguntaRepository;
    private final UsuarioRepository usuarioRepository;
    private final TestPreguntaRepository testPreguntaRepository;
    private final RespuestaRealizacionRepository respuestaRealizacionRepository;

    public Page<PreguntaResponse> listar(String texto, Pageable pageable) {
        Page<Pregunta> pagina = texto == null || texto.isBlank()
                ? preguntaRepository.findAll(pageable)
                : preguntaRepository.findByEnunciadoContainingIgnoreCase(texto.strip(), pageable);

        // Inicializa las respuestas de toda la página en una sola consulta
        preguntaRepository.findByIdIn(pagina.map(Pregunta::getId).getContent());

        return pagina.map(PreguntaResponse::from);
    }

    public PreguntaResponse obtenerPorId(Long id) {
        Pregunta pregunta = preguntaRepository.findWithDetalleById(id)
                .orElseThrow(() -> new NotFoundException("Pregunta no encontrada con id: " + id));
        return PreguntaResponse.from(pregunta);
    }

    @Transactional
    public PreguntaResponse crear(PreguntaRequest request) {
        validarReglasRespuestas(request);

        Usuario creador = obtenerUsuarioAutenticado();
        Pregunta pregunta = new Pregunta(request.enunciado(), creador);

        List<RespuestaRequest> respuestasReq = request.respuestas();
        for (int i = 0; i < respuestasReq.size(); i++) {
            RespuestaRequest respReq = respuestasReq.get(i);
            int orden = respReq.orden() != null ? respReq.orden() : (i + 1);
            pregunta.agregarRespuesta(respReq.texto(), respReq.correcta(), orden);
        }

        Pregunta guardada = preguntaRepository.save(pregunta);
        return PreguntaResponse.from(guardada);
    }

    @Transactional
    public PreguntaResponse actualizar(Long id, PreguntaRequest request) {
        validarReglasRespuestas(request);

        Pregunta pregunta = preguntaRepository.findWithDetalleById(id)
                .orElseThrow(() -> new NotFoundException("Pregunta no encontrada con id: " + id));

        Set<Long> idsActuales = pregunta.getRespuestas().stream()
                .map(Respuesta::getId)
                .collect(Collectors.toSet());

        Set<Long> idsEntrantes = new HashSet<>();
        for (RespuestaRequest respReq : request.respuestas()) {
            if (respReq.id() == null) {
                continue;
            }
            if (!idsActuales.contains(respReq.id())) {
                throw new BusinessRuleException("La respuesta con id " + respReq.id() + " no pertenece a esta pregunta");
            }
            if (!idsEntrantes.add(respReq.id())) {
                throw new BusinessRuleException("La respuesta con id " + respReq.id() + " está repetida");
            }
        }

        // 1. Comprobar que ninguna respuesta a eliminar tenga realizaciones registradas (409)
        List<Respuesta> respuestasAEliminar = pregunta.getRespuestas().stream()
                .filter(r -> r.getId() != null && !idsEntrantes.contains(r.getId()))
                .toList();

        for (Respuesta aEliminar : respuestasAEliminar) {
            if (respuestaRealizacionRepository.existsByRespuestaId(aEliminar.getId())) {
                throw new ConflictException(
                        "No se puede eliminar la respuesta con id " + aEliminar.getId()
                                + " porque ya tiene respuestas registradas en realizaciones de test"
                );
            }
        }

        // 2. Actualizar enunciado
        pregunta.setEnunciado(request.enunciado());

        // 3. Mapear existentes por ID
        Map<Long, Respuesta> mapaExistentes = pregunta.getRespuestas().stream()
                .filter(r -> r.getId() != null)
                .collect(Collectors.toMap(Respuesta::getId, Function.identity()));

        pregunta.getRespuestas().removeIf(r -> r.getId() != null && !idsEntrantes.contains(r.getId()));

        // 4. Primero actualizar existentes y añadir las nuevas (así siempre hay >= 2 respuestas y 1 correcta antes de borrar)
        List<RespuestaRequest> respuestasReq = request.respuestas();
        for (int i = 0; i < respuestasReq.size(); i++) {
            RespuestaRequest respReq = respuestasReq.get(i);
            int orden = respReq.orden() != null ? respReq.orden() : (i + 1);

            if (respReq.id() != null) {
                Respuesta existente = mapaExistentes.get(respReq.id());
                if (existente == null) {
                    throw new BusinessRuleException("La respuesta con id " + respReq.id() + " no pertenece a esta pregunta");
                }
                existente.setTexto(respReq.texto());
                existente.setCorrecta(respReq.correcta());
                existente.setOrden(orden);
            } else {
                pregunta.agregarRespuesta(respReq.texto(), respReq.correcta(), orden);
            }
        }

        // 5. Finalmente quitar las respuestas eliminadas usando el método de dominio
        for (Respuesta aEliminar : respuestasAEliminar) {
            pregunta.quitarRespuesta(aEliminar);
        }

        Pregunta actualizada = preguntaRepository.save(pregunta);
        return PreguntaResponse.from(actualizada);
    }

    @Transactional
    public void eliminar(Long id) {
        Pregunta pregunta = preguntaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pregunta no encontrada con id: " + id));

        if (testPreguntaRepository.existsByPreguntaId(id)) {
            throw new ConflictException("No se puede eliminar la pregunta porque está asociada a uno o más tests");
        }

        preguntaRepository.delete(pregunta);
    }

    private void validarReglasRespuestas(PreguntaRequest request) {
        long correctas = request.respuestas().stream()
                .filter(r -> Boolean.TRUE.equals(r.correcta()))
                .count();

        if (correctas != 1) {
            throw new BusinessRuleException("La pregunta debe tener exactamente una respuesta correcta");
        }
    }

    private Usuario obtenerUsuarioAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String identificador = auth.getName();
        return usuarioRepository.findByUsernameIgnoreCase(identificador)
                .orElseThrow(() -> new NotFoundException("Usuario autenticado no encontrado: " + identificador));
    }
}

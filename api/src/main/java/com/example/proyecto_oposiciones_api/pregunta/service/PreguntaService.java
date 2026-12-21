package com.example.proyecto_oposiciones_api.pregunta.service;

import com.example.proyecto_oposiciones_api.common.error.BusinessRuleException;
import com.example.proyecto_oposiciones_api.common.error.ConflictException;
import com.example.proyecto_oposiciones_api.common.error.NotFoundException;
import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.pregunta.domain.Respuesta;
import com.example.proyecto_oposiciones_api.pregunta.dto.PreguntaRequest;
import com.example.proyecto_oposiciones_api.pregunta.dto.PreguntaResponse;
import com.example.proyecto_oposiciones_api.pregunta.dto.RespuestaRequest;
import com.example.proyecto_oposiciones_api.pregunta.dto.TestAsociadoResponse;
import com.example.proyecto_oposiciones_api.pregunta.repository.PreguntaRepository;
import com.example.proyecto_oposiciones_api.realizacion.repository.RespuestaRealizacionRepository;
import com.example.proyecto_oposiciones_api.test.repository.TestPreguntaRepository;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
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

    /** Propiedad de ordenación virtual: número de tests a los que está asociada la pregunta. */
    public static final String ORDEN_POR_TESTS = "numeroTests";

    private static final Instant SIN_LIMITE_INFERIOR = Instant.parse("1970-01-01T00:00:00Z");
    private static final Instant SIN_LIMITE_SUPERIOR = Instant.parse("9999-01-01T00:00:00Z");

    /**
     * Listado con filtros opcionales: texto del enunciado y fechas de creación (días completos en
     * UTC, ambos extremos incluidos). Se puede ordenar también por {@value #ORDEN_POR_TESTS}.
     */
    public Page<PreguntaResponse> listar(String texto, LocalDate desde, LocalDate hasta, Pageable pageable) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new BusinessRuleException("La fecha «desde» no puede ser posterior a la fecha «hasta»");
        }
        String textoBuscado = texto == null ? "" : texto.strip();
        Instant inicio = desde == null ? SIN_LIMITE_INFERIOR : desde.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant fin = hasta == null ? SIN_LIMITE_SUPERIOR : hasta.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        Sort.Order ordenPorTests = pageable.getSort().getOrderFor(ORDEN_POR_TESTS);
        Page<Pregunta> pagina;
        if (ordenPorTests == null) {
            pagina = preguntaRepository.buscar(textoBuscado, inicio, fin, pageable);
        } else {
            Pageable sinOrden = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
            pagina = ordenPorTests.isAscending()
                    ? preguntaRepository.buscarOrdenadasPorTestsAsc(textoBuscado, inicio, fin, sinOrden)
                    : preguntaRepository.buscarOrdenadasPorTestsDesc(textoBuscado, inicio, fin, sinOrden);
        }

        // Inicializa las respuestas de toda la página en una sola consulta
        List<Long> ids = pagina.map(Pregunta::getId).getContent();
        preguntaRepository.findByIdIn(ids);

        Map<Long, List<TestAsociadoResponse>> tests = ids.isEmpty()
                ? Map.of()
                : testPreguntaRepository.findTestsPorPreguntaIds(ids).stream()
                        .collect(Collectors.groupingBy(
                                TestPreguntaRepository.TestDePregunta::getPreguntaId,
                                Collectors.mapping(
                                        t -> new TestAsociadoResponse(t.getTestId(), t.getNombre()),
                                        Collectors.toList())));

        return pagina.map(p -> PreguntaResponse.from(p, tests.getOrDefault(p.getId(), List.of())));
    }

    private List<TestAsociadoResponse> testsDe(Long preguntaId) {
        return testPreguntaRepository.findTestsPorPreguntaIds(List.of(preguntaId)).stream()
                .map(t -> new TestAsociadoResponse(t.getTestId(), t.getNombre()))
                .toList();
    }

    public PreguntaResponse obtenerPorId(Long id) {
        Pregunta pregunta = preguntaRepository.findWithDetalleById(id)
                .orElseThrow(() -> new NotFoundException("Pregunta no encontrada con id: " + id));
        return PreguntaResponse.from(pregunta, testsDe(id));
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
        return PreguntaResponse.from(guardada, List.of());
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
        return PreguntaResponse.from(actualizada, testsDe(id));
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
        boolean hayCorrecta = request.respuestas().stream()
                .anyMatch(r -> Boolean.TRUE.equals(r.correcta()));

        if (!hayCorrecta) {
            throw new BusinessRuleException("La pregunta debe tener al menos una respuesta correcta");
        }
    }

    private Usuario obtenerUsuarioAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String identificador = auth.getName();
        return usuarioRepository.findByUsernameIgnoreCase(identificador)
                .orElseThrow(() -> new NotFoundException("Usuario autenticado no encontrado: " + identificador));
    }
}

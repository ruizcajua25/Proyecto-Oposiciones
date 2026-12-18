package com.example.proyecto_oposiciones_api.realizacion.repository;

import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.domain.RealizacionTest;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RealizacionTestRepository extends JpaRepository<RealizacionTest, Long> {

    Optional<RealizacionTest> findByUsuarioIdAndTestIdAndEstado(
            Long usuarioId, Long testId, EstadoRealizacion estado);

    boolean existsByTestId(Long testId);

    Optional<RealizacionTest> findByIdAndUsuarioUsernameIgnoreCase(Long id, String username);

    /** Historial paginado: carga el test en la misma consulta para no lanzar una por fila. */
    @EntityGraph(attributePaths = "test")
    Page<RealizacionTest> findByUsuarioUsernameIgnoreCase(String username, Pageable pageable);

    /** Historial paginado filtrado por estado (p. ej. solo las FINALIZADA). */
    @EntityGraph(attributePaths = "test")
    Page<RealizacionTest> findByUsuarioUsernameIgnoreCaseAndEstado(
            String username, EstadoRealizacion estado, Pageable pageable);

    /** Detalle de una realización propia con respuestas, preguntas y selecciones en una consulta. */
    @EntityGraph(
            attributePaths = {
                    "test",
                    "respuestas",
                    "respuestas.pregunta",
                    "respuestas.respuestasSeleccionadas"
            })
    Optional<RealizacionTest> findDetalleByIdAndUsuarioUsernameIgnoreCase(Long id, String username);
}

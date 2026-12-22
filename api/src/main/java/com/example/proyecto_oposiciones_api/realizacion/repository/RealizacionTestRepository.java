package com.example.proyecto_oposiciones_api.realizacion.repository;

import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.domain.RealizacionTest;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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

    /** T-64: en blanco también cuenta, porque se guarda con correcta=false (RN-12). */
    @Query("""
            select distinct p from RespuestaRealizacion rr
            join rr.pregunta p
            join rr.realizacion r
            where rr.correcta = false
              and r.estado = :estado
              and r.test.activo = true
              and lower(r.usuario.username) = lower(:username)
            order by p.id
            """)
    List<Pregunta> findPreguntasFalladasEnTestsActivos(String username, EstadoRealizacion estado);
// [T-64] FIN CAMBIO

}

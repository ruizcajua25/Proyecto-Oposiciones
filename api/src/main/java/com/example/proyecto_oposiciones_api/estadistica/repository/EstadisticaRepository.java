package com.example.proyecto_oposiciones_api.estadistica.repository;

import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.domain.RespuestaRealizacion;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/**
 * Consultas agregadas de las estadísticas: todo el cálculo lo hace la base de datos (RN-15: solo
 * cuentan las realizaciones FINALIZADA del usuario). No se cargan realizaciones en memoria.
 */
public interface EstadisticaRepository extends Repository<RespuestaRealizacion, Long> {

  /** Totales del usuario: intentos, preguntas y aciertos (respuestas correctas). */
  @Query(
      """
      select new com.example.proyecto_oposiciones_api.estadistica.repository.EstadisticaRepository$Totales(
          count(distinct r.id), count(rr.id), count(case when rr.correcta = true then 1 end))
      from RespuestaRealizacion rr join rr.realizacion r
      where r.estado = :estado and lower(r.usuario.username) = lower(:username)
      """)
  Totales totales(
      @Param("username") String username, @Param("estado") EstadoRealizacion estado);

  /** Preguntas sin responder: incorrectas sin ninguna opción marcada. */
  @Query(
      """
      select count(rr.id)
      from RespuestaRealizacion rr join rr.realizacion r
      where r.estado = :estado and lower(r.usuario.username) = lower(:username)
        and rr.correcta = false and rr.respuestasSeleccionadas is empty
      """)
  long sinResponder(
      @Param("username") String username, @Param("estado") EstadoRealizacion estado);

  /** Un intento por fila, del más reciente al más antiguo (la paginación limita cuántos). */
  @Query(
      """
      select new com.example.proyecto_oposiciones_api.estadistica.repository.EstadisticaRepository$Intento(
          r.id, r.fechaFin, r.test.nombre, count(rr.id), count(case when rr.correcta = true then 1 end))
      from RealizacionTest r join r.respuestas rr
      where r.estado = :estado and lower(r.usuario.username) = lower(:username)
      group by r.id, r.fechaFin, r.test.nombre
      order by r.fechaFin desc
      """)
  List<Intento> ultimosIntentos(
      @Param("username") String username,
      @Param("estado") EstadoRealizacion estado,
      Pageable pageable);

  /** Aciertos agrupados por etiqueta del test. */
  @Query(
      """
      select new com.example.proyecto_oposiciones_api.estadistica.repository.EstadisticaRepository$Grupo(
          e.id, e.nombre, count(distinct r.id), count(rr.id), count(case when rr.correcta = true then 1 end))
      from RealizacionTest r join r.test t join t.etiquetas e join r.respuestas rr
      where r.estado = :estado and lower(r.usuario.username) = lower(:username)
      group by e.id, e.nombre
      order by e.nombre
      """)
  List<Grupo> porEtiqueta(
      @Param("username") String username, @Param("estado") EstadoRealizacion estado);

  /** Realizaciones y aciertos agrupados por test. */
  @Query(
      """
      select new com.example.proyecto_oposiciones_api.estadistica.repository.EstadisticaRepository$Grupo(
          t.id, t.nombre, count(distinct r.id), count(rr.id), count(case when rr.correcta = true then 1 end))
      from RealizacionTest r join r.test t join r.respuestas rr
      where r.estado = :estado and lower(r.usuario.username) = lower(:username)
      group by t.id, t.nombre
      order by t.nombre
      """)
  List<Grupo> porTest(
      @Param("username") String username, @Param("estado") EstadoRealizacion estado);

  /** Realizaciones finalizadas del usuario con sus totales de aciertos y tiempos. */
  @Query(
          """
          select new com.example.proyecto_oposiciones_api.estadistica.repository.EstadisticaRepository$IntentoPorTest(
              r.test.id, r.id, r.fechaInicio, r.fechaFin, r.puntuacionObtenida, r.puntuacionMaxima,
              count(rr.id), count(case when rr.correcta = true then 1 end))
          from RealizacionTest r left join r.respuestas rr
          where r.estado = :estado and lower(r.usuario.username) = lower(:username)
          group by r.test.id, r.id, r.fechaInicio, r.fechaFin, r.puntuacionObtenida, r.puntuacionMaxima
          order by r.fechaFin desc
          """)
  List<IntentoPorTest> intentosPorTest(
          @Param("username") String username, @Param("estado") EstadoRealizacion estado);
  /** Totales globales: preguntas respondidas, correctas y sin responder. */
  record Totales(long intentos, long preguntas, long aciertos) {}

  record Intento(
      Long realizacionId, Instant fecha, String testNombre, long preguntas, long aciertos) {}

  record Grupo(Long id, String nombre, long realizaciones, long preguntas, long aciertos) {}

  record IntentoPorTest(
          Long testId,
          Long realizacionId,
          Instant fechaInicio,
          Instant fechaFin,
          java.math.BigDecimal puntuacionObtenida,
          java.math.BigDecimal puntuacionMaxima,
          long preguntas,
          long aciertos) {}
}

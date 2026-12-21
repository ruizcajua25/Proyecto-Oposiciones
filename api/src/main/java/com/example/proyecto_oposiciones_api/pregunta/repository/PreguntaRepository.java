package com.example.proyecto_oposiciones_api.pregunta.repository;

import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    @EntityGraph(attributePaths = {"respuestas"})
    Optional<Pregunta> findWithDetalleById(Long id);

    /**
     * Listado filtrado por texto del enunciado (sin distinguir mayúsculas) y fecha de creación
     * ({@code desde} incluido, {@code hasta} excluido). Sin grafo a propósito: paginar junto a una
     * colección obliga a Hibernate a paginar en memoria.
     */
    @Query("""
            select p from Pregunta p
            where lower(p.enunciado) like lower(concat('%', :texto, '%'))
              and p.fechaCreacion >= :desde and p.fechaCreacion < :hasta
            """)
    Page<Pregunta> buscar(@Param("texto") String texto, @Param("desde") Instant desde,
                          @Param("hasta") Instant hasta, Pageable pageable);

    /** Igual que {@link #buscar}, ordenado por número de tests asociados (ascendente). */
    @Query(value = """
            select p from Pregunta p
            where lower(p.enunciado) like lower(concat('%', :texto, '%'))
              and p.fechaCreacion >= :desde and p.fechaCreacion < :hasta
            order by (select count(tp) from TestPregunta tp where tp.pregunta = p) asc, p.id asc
            """,
            countQuery = """
            select count(p) from Pregunta p
            where lower(p.enunciado) like lower(concat('%', :texto, '%'))
              and p.fechaCreacion >= :desde and p.fechaCreacion < :hasta
            """)
    Page<Pregunta> buscarOrdenadasPorTestsAsc(@Param("texto") String texto, @Param("desde") Instant desde,
                                              @Param("hasta") Instant hasta, Pageable pageable);

    /** Igual que {@link #buscar}, ordenado por número de tests asociados (descendente). */
    @Query(value = """
            select p from Pregunta p
            where lower(p.enunciado) like lower(concat('%', :texto, '%'))
              and p.fechaCreacion >= :desde and p.fechaCreacion < :hasta
            order by (select count(tp) from TestPregunta tp where tp.pregunta = p) desc, p.id asc
            """,
            countQuery = """
            select count(p) from Pregunta p
            where lower(p.enunciado) like lower(concat('%', :texto, '%'))
              and p.fechaCreacion >= :desde and p.fechaCreacion < :hasta
            """)
    Page<Pregunta> buscarOrdenadasPorTestsDesc(@Param("texto") String texto, @Param("desde") Instant desde,
                                               @Param("hasta") Instant hasta, Pageable pageable);

    /** Segunda consulta del listado: carga de una vez las respuestas de la página (sin N+1). */
    @EntityGraph(attributePaths = {"respuestas"})
    List<Pregunta> findByIdIn(Collection<Long> ids);
}

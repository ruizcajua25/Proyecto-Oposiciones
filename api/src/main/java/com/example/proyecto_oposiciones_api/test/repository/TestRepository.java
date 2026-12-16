package com.example.proyecto_oposiciones_api.test.repository;

import com.example.proyecto_oposiciones_api.test.domain.Test;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TestRepository extends JpaRepository<Test, Long>, JpaSpecificationExecutor<Test> {

  /**
   * Listado: segunda consulta que carga las etiquetas de los tests de la página con un grafo de
   * entidad. Se hace aparte de la paginación porque paginar sobre un fetch de colección obliga a
   * Hibernate a paginar en memoria.
   */
  long countByActivo(boolean activo);

  @EntityGraph(attributePaths = "etiquetas")
  List<Test> findByIdIn(Collection<Long> ids);

  /** Detalle: una sola consulta con fetch join de etiquetas y creador. */
  @Query(
      "select t from Test t left join fetch t.etiquetas join fetch t.creadoPor where t.id = :id")
  Optional<Test> findDetalleById(@Param("id") Long id);
}

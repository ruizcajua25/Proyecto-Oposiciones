package com.example.proyecto_oposiciones_api.etiqueta.repository;

import com.example.proyecto_oposiciones_api.etiqueta.domain.Etiqueta;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EtiquetaRepository extends JpaRepository<Etiqueta, Long> {

  Optional<Etiqueta> findByNombreIgnoreCase(String nombre);

  boolean existsByNombreIgnoreCase(String nombre);

  /**
   * Para editar: ignora la propia etiqueta.
   */
  boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

  /**
   * Borra solo las filas de la tabla intermedia (ENTIDADES.md §4). Llamar antes de
   * {@code deleteById}, porque {@code Test} es el lado dueño y Hibernate no las limpia desde
   * {@code Etiqueta}.
   */
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query(value = "DELETE FROM test_etiqueta WHERE etiqueta_id = :etiquetaId", nativeQuery = true)
  void desvincularDeTests(@Param("etiquetaId") Long etiquetaId);
}

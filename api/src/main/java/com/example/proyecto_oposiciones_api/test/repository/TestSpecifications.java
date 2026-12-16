package com.example.proyecto_oposiciones_api.test.repository;

import com.example.proyecto_oposiciones_api.etiqueta.domain.Etiqueta;
import com.example.proyecto_oposiciones_api.test.domain.Test;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

public final class TestSpecifications {

  private TestSpecifications() {}

  /** Combina los filtros opcionales; {@code activo == null} no filtra por estado. */
  public static Specification<Test> filtro(String nombre, Long etiquetaId, Boolean activo) {
    Specification<Test> spec = (root, query, cb) -> cb.conjunction();
    if (activo != null) {
      spec = spec.and(activo(activo));
    }
    if (nombre != null && !nombre.isBlank()) {
      spec = spec.and(nombreContiene(nombre.strip()));
    }
    if (etiquetaId != null) {
      spec = spec.and(conEtiqueta(etiquetaId));
    }
    return spec;
  }

  private static Specification<Test> activo(boolean activo) {
    return (root, query, cb) -> cb.equal(root.get("activo"), activo);
  }

  private static Specification<Test> nombreContiene(String texto) {
    String patron = "%" + escapar(texto.toLowerCase()) + "%";
    return (root, query, cb) -> cb.like(cb.lower(root.get("nombre")), patron, '\\');
  }

  private static Specification<Test> conEtiqueta(Long etiquetaId) {
    return (root, query, cb) -> {
      Join<Test, Etiqueta> etiquetas = root.join("etiquetas");
      return cb.equal(etiquetas.get("id"), etiquetaId);
    };
  }

  private static String escapar(String texto) {
    return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
  }
}

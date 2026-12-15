package com.example.proyecto_oposiciones_api.etiqueta.domain;

import com.example.proyecto_oposiciones_api.test.domain.Test;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Etiqueta para clasificar tests (fácil, medio, difícil, simulacro...). ENTIDADES.md §3.2.
 *
 * <p>La unicidad sin distinguir mayúsculas NO se puede garantizar solo con la restricción de
 * columna: la comprueba el servicio con {@code EtiquetaRepository.existsByNombreIgnoreCase}.
 */
@Entity
@Table(
    name = "etiquetas",
    uniqueConstraints = @UniqueConstraint(name = "uk_etiquetas_nombre", columnNames = "nombre"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(onlyExplicitlyIncluded = true)
public class Etiqueta {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @ToString.Include
  private Long id;

  @NotBlank
  @Size(min = 2, max = 30)
  @Column(nullable = false, length = 30)
  @Setter
  @ToString.Include
  private String nombre;

  /**
   * Lado inverso de {@link Test#getEtiquetas()}. La dueña de la relación es {@code Test}.
   */
  @ManyToMany(mappedBy = "etiquetas", fetch = FetchType.LAZY)
  private Set<Test> tests = new HashSet<>();

  public Etiqueta(String nombre) {
    this.nombre = nombre;
  }

  /**
   * Vista de solo lectura; para modificar usar {@code Test.agregarEtiqueta/quitarEtiqueta}.
   */
  public Set<Test> getTests() {
    return Collections.unmodifiableSet(tests);
  }

  /**
   * Uso interno de {@link Test#agregarEtiqueta(Etiqueta)}: sincroniza el lado inverso.
   */
  public void vincularTest(Test test) {
    tests.add(test);
  }

  /**
   * Uso interno de {@link Test#quitarEtiqueta(Etiqueta)}: sincroniza el lado inverso.
   */
  public void desvincularTest(Test test) {
    tests.remove(test);
  }

  // Igualdad por id (segura con proxies de Hibernate). hashCode constante para que el hash no
  // cambie cuando el id se asigna al persistir; las entidades sin id solo son iguales a sí mismas.
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Etiqueta other)) {
      return false;
    }
    return getId() != null && getId().equals(other.getId());
  }

  @Override
  public int hashCode() {
    return Etiqueta.class.hashCode();
  }
}

package com.example.proyecto_oposiciones_api.test.domain;

import com.example.proyecto_oposiciones_api.etiqueta.domain.Etiqueta;
import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Test (conjunto de preguntas). ENTIDADES.md §3.3. El borrado es lógico ({@code activo=false}).
 *
 * <p>Es el lado dueño de la relación N:M con {@link Etiqueta} (tabla {@code test_etiqueta}) y de
 * la composición de preguntas ({@link TestPregunta}). Las colecciones se exponen en solo lectura:
 * se modifican con los métodos {@code agregar*}/{@code quitar*}, que mantienen ambos lados.
 */
@Entity
@Table(name = "tests")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(onlyExplicitlyIncluded = true)
public class Test {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @ToString.Include
  private Long id;

  @NotBlank
  @Size(min = 3, max = 150)
  @Column(nullable = false, length = 150)
  @Setter
  @ToString.Include
  private String nombre;

  @Size(max = 1000)
  @Column(length = 1000)
  @Setter
  private String descripcion;

  @Column(nullable = false)
  @Setter
  @ToString.Include
  private boolean activo = true;

  /**
   * Debe ser un usuario con rol ADMIN (regla que valida el servicio, no el mapeo).
   */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "creado_por", nullable = false, updatable = false)
  private Usuario creadoPor;

  @Column(name = "fecha_creacion", nullable = false, updatable = false)
  @JdbcTypeCode(SqlTypes.TIMESTAMP)
  private Instant fechaCreacion;

  @Column(name = "fecha_modificacion")
  @JdbcTypeCode(SqlTypes.TIMESTAMP)
  private Instant fechaModificacion;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(
      name = "test_etiqueta",
      joinColumns = @JoinColumn(name = "test_id"),
      inverseJoinColumns = @JoinColumn(name = "etiqueta_id"))
  private Set<Etiqueta> etiquetas = new HashSet<>();

  @OneToMany(
      mappedBy = "test",
      fetch = FetchType.LAZY,
      cascade = CascadeType.ALL,
      orphanRemoval = true)
  @OrderBy("orden ASC")
  private List<TestPregunta> preguntas = new ArrayList<>();

  public Test(String nombre, String descripcion, Usuario creadoPor) {
    this.nombre = nombre;
    this.descripcion = descripcion;
    this.creadoPor = creadoPor;
  }

  @PrePersist
  void alCrear() {
    this.fechaCreacion = Instant.now();
  }

  @PreUpdate
  void alActualizar() {
    this.fechaModificacion = Instant.now();
  }

  /**
   * Cambios solo en las colecciones (etiquetas, preguntas) no siempre disparan {@code @PreUpdate};
   * el servicio puede llamar a esto para dejar constancia de la edición.
   */
  public void marcarComoModificado() {
    this.fechaModificacion = Instant.now();
  }

  public Set<Etiqueta> getEtiquetas() {
    return Collections.unmodifiableSet(etiquetas);
  }

  public List<TestPregunta> getPreguntas() {
    return Collections.unmodifiableList(preguntas);
  }

  // ---- Etiquetas (N:M, sincroniza ambos lados) ----

  public void agregarEtiqueta(Etiqueta etiqueta) {
    if (etiquetas.add(etiqueta)) {
      etiqueta.vincularTest(this);
    }
  }

  public void quitarEtiqueta(Etiqueta etiqueta) {
    if (etiquetas.remove(etiqueta)) {
      etiqueta.desvincularTest(this);
    }
  }

  // ---- Preguntas (composición con datos propios) ----

  /**
   * Añade una pregunta con su puntuación y orden dentro de este test. No comprueba duplicados
   * (RN-07) ni el bloqueo por realizaciones (RN-08): lo hace el servicio; la BD garantiza la
   * unicidad (test_id, pregunta_id).
   */
  public TestPregunta agregarPregunta(Pregunta pregunta, BigDecimal puntuacion, int orden) {
    TestPregunta tp = new TestPregunta(this, pregunta, puntuacion, orden);
    preguntas.add(tp);
    return tp;
  }

  public void quitarPregunta(TestPregunta testPregunta) {
    preguntas.remove(testPregunta); // orphanRemoval borra la fila
  }

  /**
   * Derivado (no se almacena): suma de las puntuaciones. Inicializa la colección LAZY.
   */
  public BigDecimal calcularPuntuacionMaxima() {
    return preguntas.stream()
        .map(TestPregunta::getPuntuacion)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Test other)) {
      return false;
    }
    return getId() != null && getId().equals(other.getId());
  }

  @Override
  public int hashCode() {
    return Test.class.hashCode();
  }
}

package com.example.proyecto_oposiciones_api.test.domain;

import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Asociación Test–Pregunta con datos propios (puntuación y orden dentro de ese test). ENTIDADES.md
 * §3.6. Se crea desde {@link Test#agregarPregunta}.
 */
@Entity
@Table(
    name = "test_preguntas",
    uniqueConstraints =
    @UniqueConstraint(
        name = "uk_test_preguntas_test_pregunta",
        columnNames = {"test_id", "pregunta_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(onlyExplicitlyIncluded = true)
public class TestPregunta {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @ToString.Include
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "test_id", nullable = false, updatable = false)
  private Test test;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "pregunta_id", nullable = false, updatable = false)
  private Pregunta pregunta;

  @NotNull
  @DecimalMin(value = "0.00", inclusive = false)
  @Digits(integer = 3, fraction = 2)
  @Column(nullable = false, precision = 5, scale = 2)
  @Setter
  @ToString.Include
  private BigDecimal puntuacion = new BigDecimal("1.00");

  @Min(1)
  @Column(nullable = false)
  @Setter
  @ToString.Include
  private int orden;

  TestPregunta(Test test, Pregunta pregunta, BigDecimal puntuacion, int orden) {
    this.test = test;
    this.pregunta = pregunta;
    if (puntuacion != null) {
      this.puntuacion = puntuacion;
    }
    this.orden = orden;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof TestPregunta other)) {
      return false;
    }
    return getId() != null && getId().equals(other.getId());
  }

  @Override
  public int hashCode() {
    return TestPregunta.class.hashCode();
  }
}

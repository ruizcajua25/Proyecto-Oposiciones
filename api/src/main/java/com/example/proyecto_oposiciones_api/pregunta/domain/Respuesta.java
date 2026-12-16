package com.example.proyecto_oposiciones_api.pregunta.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/** Respuesta de una pregunta. ENTIDADES.md §3.5. Se crea desde {@link Pregunta#agregarRespuesta}. */
@Entity
@Table(name = "respuestas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(onlyExplicitlyIncluded = true)
public class Respuesta {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @ToString.Include
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "pregunta_id", nullable = false, updatable = false)
  private Pregunta pregunta;

  @NotBlank
  @Size(max = 500)
  @Column(nullable = false, length = 500)
  @Setter
  @ToString.Include
  private String texto;

  @Column(nullable = false)
  @Setter
  @ToString.Include
  private boolean correcta = false;

  @NotNull
  @Min(1)
  @Column(nullable = false)
  @Setter
  @ToString.Include
  private Integer orden;

  /** Solo en memoria: permite validar la pregunta cuando orphanRemoval elimina esta respuesta. */
  @Transient
  @Getter(AccessLevel.NONE)
  private Pregunta preguntaAnterior;

  Respuesta(Pregunta pregunta, String texto, boolean correcta, Integer orden) {
    this.pregunta = pregunta;
    this.texto = texto;
    this.correcta = correcta;
    this.orden = orden;
  }

  /** Uso interno de {@link Pregunta#quitarRespuesta}: sincroniza el lado dueño. */
  void desvincular() {
    this.preguntaAnterior = this.pregunta;
    this.pregunta = null;
  }

  // Cambiar o borrar una respuesta no dispara el @PreUpdate de Pregunta, así que RN-05 se
  // comprueba también desde aquí.
  @PreUpdate
  @PreRemove
  void validarPregunta() {
    Pregunta afectada = pregunta != null ? pregunta : preguntaAnterior;
    if (afectada != null) {
      afectada.validarRespuestas();
    }
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Respuesta other)) {
      return false;
    }
    return getId() != null && getId().equals(other.getId());
  }

  @Override
  public int hashCode() {
    return Respuesta.class.hashCode();
  }
}

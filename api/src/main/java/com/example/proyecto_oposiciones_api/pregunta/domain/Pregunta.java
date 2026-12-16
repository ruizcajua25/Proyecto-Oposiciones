package com.example.proyecto_oposiciones_api.pregunta.domain;

import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.Hibernate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "preguntas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(onlyExplicitlyIncluded = true)
public class Pregunta {

    private static final int MINIMO_RESPUESTAS = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @NotBlank
    @Size(max = 1000)
    @Column(nullable = false, length = 1000)
    @Setter
    @ToString.Include
    private String enunciado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creado_por", nullable = false, updatable = false)
    private Usuario creadoPor;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    private Instant fechaCreacion;

    @OneToMany(
            mappedBy = "pregunta",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    @OrderBy("orden ASC")
    private List<Respuesta> respuestas = new ArrayList<>();

    public Pregunta(String enunciado, Usuario creadoPor) {
        this.enunciado = enunciado;
        this.creadoPor = creadoPor;
    }

    public List<Respuesta> getRespuestas() {
        return Collections.unmodifiableList(respuestas);
    }

    public Respuesta agregarRespuesta(String texto, boolean correcta, int orden) {
        Respuesta respuesta = new Respuesta(this, texto, correcta, orden);
        respuestas.add(respuesta);
        return respuesta;
    }

    public void quitarRespuesta(Respuesta respuesta) {
        if (respuestas.remove(respuesta)) {
            respuesta.desvincular();
        }
    }

    public void validarRespuestas() {
        if (respuestas.size() < MINIMO_RESPUESTAS) {
            throw new IllegalStateException("Una pregunta debe tener al menos 2 respuestas");
        }
        if (respuestas.stream().noneMatch(Respuesta::isCorrecta)) {
            throw new IllegalStateException("Una pregunta debe tener al menos 1 respuesta correcta");
        }
    }

    @PrePersist
    void alCrear() {
        validarRespuestas();
        if (this.fechaCreacion == null) {
            this.fechaCreacion = Instant.now();
        }
    }

    @PreUpdate
    void alActualizar() {
        if (Hibernate.isInitialized(respuestas)) {
            validarRespuestas();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Pregunta other)) {
            return false;
        }
        return getId() != null && getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return Pregunta.class.hashCode();
    }
}

package com.example.proyecto_oposiciones_api.realizacion.domain;

import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.pregunta.domain.Respuesta;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "respuestas_realizacion",
        uniqueConstraints =
        @UniqueConstraint(
                name = "uk_respuestas_realizacion_realizacion_pregunta",
                columnNames = {"realizacion_id", "pregunta_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(onlyExplicitlyIncluded = true)

public class RespuestaRealizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "realizacion_id", nullable = false, updatable = false)
    private RealizacionTest realizacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pregunta_id", nullable = false, updatable = false)
    private Pregunta pregunta;

    /** Resultado de la corrección (RN-09: todo o nada). */
    @Column(nullable = false)
    @Setter
    @ToString.Include
    private boolean correcta;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 3, fraction = 2)
    @Column(name = "puntuacion_obtenida", nullable = false, precision = 5, scale = 2)
    @Setter
    @ToString.Include
    private BigDecimal puntuacionObtenida = BigDecimal.ZERO;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "respuesta_seleccionada",
            joinColumns = @JoinColumn(name = "respuesta_realizacion_id"),
            inverseJoinColumns = @JoinColumn(name = "respuesta_id"))
    private Set<Respuesta> respuestasSeleccionadas = new HashSet<>();

    RespuestaRealizacion(
            RealizacionTest realizacion,
            Pregunta pregunta,
            boolean correcta,
            BigDecimal puntuacionObtenida) {
        this.realizacion = realizacion;
        this.pregunta = pregunta;
        this.correcta = correcta;
        if (puntuacionObtenida != null) {
            this.puntuacionObtenida = puntuacionObtenida;
        }
    }

    public Set<Respuesta> getRespuestasSeleccionadas() {
        return Collections.unmodifiableSet(respuestasSeleccionadas);
    }

    public void agregarRespuestaSeleccionada(Respuesta respuesta) {
        respuestasSeleccionadas.add(respuesta);
    }

    public void quitarRespuestaSeleccionada(Respuesta respuesta) {
        respuestasSeleccionadas.remove(respuesta);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RespuestaRealizacion other)) {
            return false;
        }
        return getId() != null && getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return RespuestaRealizacion.class.hashCode();
    }
}

package com.example.proyecto_oposiciones_api.realizacion.domain;

import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.test.domain.Test;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "realizaciones_test")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(onlyExplicitlyIncluded = true)
public class RealizacionTest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, updatable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "test_id", nullable = false, updatable = false)
    private Test test;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Setter
    @ToString.Include
    private EstadoRealizacion estado = EstadoRealizacion.EN_CURSO;

    @Column(name = "fecha_inicio", nullable = false, updatable = false)
    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    private Instant fechaInicio;

    @Column(name = "fecha_fin")
    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    @Setter
    private Instant fechaFin;

    @DecimalMin("0.00")
    @Digits(integer = 5, fraction = 2)
    @Column(name = "puntuacion_obtenida", precision = 7, scale = 2)
    @Setter
    private BigDecimal puntuacionObtenida;

    @DecimalMin("0.00")
    @Digits(integer = 5, fraction = 2)
    @Column(name = "puntuacion_maxima", precision = 7, scale = 2)
    @Setter
    private BigDecimal puntuacionMaxima;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Setter
    private ModoRealizacion modo = ModoRealizacion.PRACTICA;

    @Column(name = "tiempo_limite_segundos")
    @Setter
    private Integer tiempoLimiteSegundos;

    @Column(name = "tiempo_utilizado_segundos")
    @Setter
    private Integer tiempoUtilizadoSegundos;

    @OneToMany(
            mappedBy = "realizacion",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<RespuestaRealizacion> respuestas = new ArrayList<>();

    public RealizacionTest(Usuario usuario, Test test) {
        this.usuario = usuario;
        this.test = test;
    }

    @PrePersist
    void alCrear() {
        if (this.fechaInicio == null) {
            this.fechaInicio = Instant.now();
        }
    }

    public List<RespuestaRealizacion> getRespuestas() {
        return Collections.unmodifiableList(respuestas);
    }

    // ---- Respuestas por pregunta (composición, sincroniza ambos lados) ----

    public RespuestaRealizacion agregarRespuesta(
            Pregunta pregunta, boolean correcta, BigDecimal puntuacionObtenida) {
        RespuestaRealizacion rr =
                new RespuestaRealizacion(this, pregunta, correcta, puntuacionObtenida);
        respuestas.add(rr);
        return rr;
    }

    public void quitarRespuesta(RespuestaRealizacion respuesta) {
        respuestas.remove(respuesta);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RealizacionTest other)) {
            return false;
        }
        return getId() != null && getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return RealizacionTest.class.hashCode();
    }
}

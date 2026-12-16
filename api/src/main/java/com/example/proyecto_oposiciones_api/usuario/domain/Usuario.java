package com.example.proyecto_oposiciones_api.usuario.domain;

import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/** Usuario (Entidades.md §3.1). Los usuarios no se borran: se desactivan. */
@Entity
@Table(
    name = "usuarios",
    uniqueConstraints = {
      @UniqueConstraint(name = "uk_usuarios_email", columnNames = "email"),
      @UniqueConstraint(name = "uk_usuarios_username", columnNames = "username")
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(onlyExplicitlyIncluded = true)
public class Usuario {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @ToString.Include
  private Long id;

  @NotBlank
  @Size(min = 3, max = 50)
  @Pattern(regexp = "[A-Za-z0-9._-]+", message = "solo letras, números, '.', '_' y '-'")
  @Column(nullable = false, length = 50)
  @Setter
  @ToString.Include
  private String username;

  @NotBlank
  @Email
  @Size(max = 120)
  @Column(nullable = false, length = 120)
  @Setter
  private String email;

  /** Hash BCrypt; nunca aparece en un DTO de salida. */
  @NotBlank
  @Column(nullable = false, length = 255)
  @Setter
  private String password;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  @Setter
  @ToString.Include
  private Rol rol = Rol.USER;

  @Column(nullable = false)
  @Setter
  private boolean activo = true;

  @Column(name = "fecha_creacion", nullable = false, updatable = false)
  @JdbcTypeCode(SqlTypes.TIMESTAMP)
  private Instant fechaCreacion;

  public Usuario(String username, String email, String password, Rol rol) {
    this.username = username;
    this.email = email;
    this.password = password;
    this.rol = rol;
  }

  @PrePersist
  void alCrear() {
    if (this.fechaCreacion == null) {
      this.fechaCreacion = Instant.now();
    }
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Usuario other)) {
      return false;
    }
    return getId() != null && getId().equals(other.getId());
  }

  @Override
  public int hashCode() {
    return Usuario.class.hashCode();
  }
}

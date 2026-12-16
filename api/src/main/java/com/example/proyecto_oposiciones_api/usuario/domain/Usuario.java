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
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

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
  @Column(nullable = false, length = 50)
  @Setter
  @ToString.Include
  private String username;

  @NotBlank
  @Email
  @Size(max = 150)
  @Column(nullable = false, length = 150)
  @Setter
  private String email;

  @NotBlank
  @Column(name = "password_hash", nullable = false, length = 100)
  @Setter
  private String passwordHash;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  @Setter
  @ToString.Include
  private Rol rol = Rol.ESTUDIANTE;

  @Column(nullable = false)
  @Setter
  private boolean activo = true;

  @Column(name = "fecha_registro", nullable = false, updatable = false)
  @JdbcTypeCode(SqlTypes.TIMESTAMP)
  private Instant fechaRegistro;

  public Usuario(String username, String email, String passwordHash, Rol rol) {
    this.username = username;
    this.email = email;
    this.passwordHash = passwordHash;
    this.rol = rol;
  }

  @PrePersist
  void alCrear() {
    if (this.fechaRegistro == null) {
      this.fechaRegistro = Instant.now();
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

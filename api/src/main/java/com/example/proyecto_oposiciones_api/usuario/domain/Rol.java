package com.example.proyecto_oposiciones_api.usuario.domain;

/**
 * Rol de un usuario: {@code ADMIN} y {@code GESTOR} pueden gestionar tests; {@code ESTUDIANTE}
 * solo puede realizarlos.
 */
public enum Rol {
  ESTUDIANTE,
  GESTOR,
  ADMIN
}

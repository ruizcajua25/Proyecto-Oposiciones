package com.example.proyecto_oposiciones_api.usuario.domain;

/**
 * Rol de un usuario (Entidades.md §2): {@code ADMIN} gestiona etiquetas, tests y preguntas;
 * {@code USER} los consulta y realiza.
 */
public enum Rol {
  USER,
  ADMIN
}

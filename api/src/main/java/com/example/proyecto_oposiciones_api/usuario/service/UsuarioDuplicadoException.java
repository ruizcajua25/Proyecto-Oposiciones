package com.example.proyecto_oposiciones_api.usuario.service;

/** El username o el email ya están en uso (se traduce a 409). */
public class UsuarioDuplicadoException extends RuntimeException {

  public UsuarioDuplicadoException(String mensaje) {
    super(mensaje);
  }
}

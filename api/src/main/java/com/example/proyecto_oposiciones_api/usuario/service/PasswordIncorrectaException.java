package com.example.proyecto_oposiciones_api.usuario.service;

/** La contraseña actual no coincide, o la nueva no es válida como cambio. Se traduce en un 400. */
public class PasswordIncorrectaException extends RuntimeException {

  public PasswordIncorrectaException(String message) {
    super(message);
  }
}

package com.example.proyecto_oposiciones_api.common.error;

/** La operación choca con el estado actual de los datos, p. ej. un valor único repetido (409). */
public class ConflictException extends RuntimeException {

  public ConflictException(String message) {
    super(message);
  }
}

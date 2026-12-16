package com.example.proyecto_oposiciones_api.common.error;
/**
 * La petición es válida pero incumple una regla de negocio (por ejemplo, borrar un test que ya
 * tiene realizaciones). Se traduce en un 422.
 */
public class BusinessRuleException extends RuntimeException{

    public BusinessRuleException(String message) {
        super(message);
    }
}

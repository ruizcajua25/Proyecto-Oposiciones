package com.example.proyecto_oposiciones_api.common.error;
/**
 * El recurso pedido no existe. Se traduce en un 404.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(String recurso, Object id) {
        super(recurso + " con id " + id + " no encontrado");
    }
}

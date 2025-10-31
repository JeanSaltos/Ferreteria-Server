package com.ferreteria.servidor.service.exception;

// Excepción personalizada para errores de reglas de negocio (RF3)
public class ValidacionException extends RuntimeException {
    public ValidacionException(String message) {
        super(message);
    }
}
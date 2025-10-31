package com.ferreteria.servidor.service.exception;

// Excepción para búsquedas fallidas (RF4, RF6)
public class ArticuloNoEncontradoException extends RuntimeException {
    public ArticuloNoEncontradoException(String message) {
        super(message);
    }
}
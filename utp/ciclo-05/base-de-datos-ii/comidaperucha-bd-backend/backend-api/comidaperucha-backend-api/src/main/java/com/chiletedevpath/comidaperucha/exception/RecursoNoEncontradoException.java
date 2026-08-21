package com.chiletedevpath.comidaperucha.exception;

/**
 * Excepción personalizada para indicar que un recurso solicitado no existe.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}

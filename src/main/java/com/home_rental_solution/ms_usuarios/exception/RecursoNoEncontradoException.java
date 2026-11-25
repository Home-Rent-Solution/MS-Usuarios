package com.home_rental_solution.ms_usuarios.exception;

// Se responde con 404
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}

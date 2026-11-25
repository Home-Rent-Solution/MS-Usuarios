package com.home_rental_solution.ms_usuarios.exception;

// Se responde con 409: por ejemplo, un correo o RUN que ya está registrado
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}

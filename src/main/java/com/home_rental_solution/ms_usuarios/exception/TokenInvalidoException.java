package com.home_rental_solution.ms_usuarios.exception;

// Se responde con 401: token alterado, vencido o de un tipo que no corresponde
public class TokenInvalidoException extends RuntimeException {
    public TokenInvalidoException(String mensaje) {
        super(mensaje);
    }
}

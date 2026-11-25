package com.home_rental_solution.ms_usuarios.exception;

// Se responde con 503: otro microservicio que se necesita no está respondiendo
public class ServicioNoDisponibleException extends RuntimeException {
    public ServicioNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}

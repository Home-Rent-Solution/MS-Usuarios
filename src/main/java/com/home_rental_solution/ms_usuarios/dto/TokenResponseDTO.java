package com.home_rental_solution.ms_usuarios.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Respuesta del registro, el login y la renovacion.
// tokenAcceso dura minutos y se envia en cada peticion; tokenRenovacion dura dias
// y solo sirve para pedir un token de acceso nuevo.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponseDTO {

    private String tokenAcceso;
    private String tokenRenovacion;
    private String tipo;
    private long expiraEnSegundos;
    private UsuarioResponseDTO usuario;
}

package com.home_rental_solution.ms_usuarios.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

// Lo que pide MS-Inquilinos para crear un perfil (mismos nombres de campo que su RequestDTO)
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PerfilInquilinoDTO {

    private String nombre;
    private String email;
}

package com.home_rental_solution.ms_usuarios.dto;

import com.home_rental_solution.ms_usuarios.model.Rol;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

// Lo que se muestra de un usuario. No incluye la contraseña.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponseDTO {

    private Long idUsuario;
    private String run;
    private String nombre;
    private String apellidos;
    private String correo;
    private Rol rol;
    private LocalDate fechaNacimiento;
    private String region;
    private String comuna;
    private String direccion;
}

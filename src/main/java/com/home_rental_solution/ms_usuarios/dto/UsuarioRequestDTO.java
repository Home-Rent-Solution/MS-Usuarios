package com.home_rental_solution.ms_usuarios.dto;

import com.home_rental_solution.ms_usuarios.model.Rol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

// Datos que usa el administrador para crear o editar usuarios.
// La contraseña es obligatoria al crear; al editar, si viene vacía se mantiene la anterior.
@Getter
@Setter
public class UsuarioRequestDTO {

    @Schema(example = "222222222")
    @NotBlank(message = "El RUN es obligatorio")
    @Pattern(regexp = "^[0-9]{6,8}[0-9Kk]$",
            message = "Ingresa el RUN sin puntos ni guion, entre 7 y 9 caracteres")
    private String run;

    @Schema(example = "Matias")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 50, message = "El nombre puede tener máximo 50 caracteres")
    private String nombre;

    @Schema(example = "Silva Perez")
    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 100, message = "Los apellidos pueden tener máximo 100 caracteres")
    private String apellidos;

    @Schema(example = "matias.silva@gmail.com")
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El formato del correo no es válido")
    @Size(max = 100, message = "El correo puede tener máximo 100 caracteres")
    private String correo;

    @Schema(example = "miClave1")
    @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres")
    private String clave;

    @Schema(example = "ANFITRION")
    @NotNull(message = "El rol es obligatorio")
    private Rol rol;

    private LocalDate fechaNacimiento;

    @Size(max = 60)
    private String region;

    @Size(max = 60)
    private String comuna;

    @Size(max = 200)
    private String direccion;
}

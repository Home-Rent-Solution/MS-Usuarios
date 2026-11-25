package com.home_rental_solution.ms_usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

// Datos del formulario de registro del frontend. Siempre crea un INQUILINO.
@Getter
@Setter
public class RegistroRequestDTO {

    @Schema(example = "123456785")
    @NotBlank(message = "El RUN es obligatorio")
    @Pattern(regexp = "^[0-9]{6,8}[0-9Kk]$",
            message = "Ingresa el RUN sin puntos ni guion, entre 7 y 9 caracteres")
    private String run;

    @Schema(example = "Camila")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 50, message = "El nombre puede tener máximo 50 caracteres")
    private String nombre;

    @Schema(example = "Rojas Diaz")
    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 100, message = "Los apellidos pueden tener máximo 100 caracteres")
    private String apellidos;

    @Schema(example = "camila.rojas@gmail.com")
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El formato del correo no es válido")
    @Size(max = 100, message = "El correo puede tener máximo 100 caracteres")
    private String correo;

    @Schema(example = "miClave1")
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres")
    private String clave;

    @Schema(example = "2000-05-20")
    private LocalDate fechaNacimiento;

    @Schema(example = "Region Metropolitana")
    @Size(max = 60)
    private String region;

    @Schema(example = "Nunoa")
    @Size(max = 60)
    private String comuna;

    @Schema(example = "Av. Irarrazaval 1234")
    @Size(max = 200)
    private String direccion;
}

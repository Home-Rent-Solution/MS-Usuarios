package com.home_rental_solution.ms_usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDTO {

    @Schema(example = "camila.rojas@gmail.com")
    @NotBlank(message = "El correo es obligatorio")
    private String correo;

    @Schema(example = "miClave1")
    @NotBlank(message = "La contraseña es obligatoria")
    private String clave;
}

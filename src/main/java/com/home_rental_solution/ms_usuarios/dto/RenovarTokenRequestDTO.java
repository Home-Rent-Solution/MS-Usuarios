package com.home_rental_solution.ms_usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RenovarTokenRequestDTO {

    @NotBlank(message = "El token de renovación es obligatorio")
    private String tokenRenovacion;
}

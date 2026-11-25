package com.home_rental_solution.ms_usuarios.controller;

import com.home_rental_solution.ms_usuarios.dto.LoginRequestDTO;
import com.home_rental_solution.ms_usuarios.dto.RegistroRequestDTO;
import com.home_rental_solution.ms_usuarios.dto.RenovarTokenRequestDTO;
import com.home_rental_solution.ms_usuarios.dto.TokenResponseDTO;
import com.home_rental_solution.ms_usuarios.dto.UsuarioResponseDTO;
import com.home_rental_solution.ms_usuarios.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Registro, inicio de sesión y renovación del token JWT")
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    @Operation(summary = "Registrar una cuenta", description = "Crea un usuario con rol INQUILINO y devuelve sus tokens.")
    @ApiResponse(responseCode = "201", description = "Cuenta creada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "409", description = "El correo o el RUN ya están registrados")
    @ApiResponse(responseCode = "503", description = "MS-Inquilinos no responde: no se pudo crear el perfil")
    public ResponseEntity<TokenResponseDTO> registrar(@Valid @RequestBody RegistroRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(dto));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Devuelve el token de acceso y el de renovación.")
    @ApiResponse(responseCode = "200", description = "Sesión iniciada")
    @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos")
    public ResponseEntity<TokenResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        return ResponseEntity.ok(authService.login(dto));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar el token", description = "Recibe el token de renovación y entrega tokens nuevos.")
    @ApiResponse(responseCode = "200", description = "Tokens renovados")
    @ApiResponse(responseCode = "401", description = "Token de renovación inválido o vencido")
    public ResponseEntity<TokenResponseDTO> renovar(@Valid @RequestBody RenovarTokenRequestDTO dto) {
        return ResponseEntity.ok(authService.renovar(dto.getTokenRenovacion()));
    }

    @GetMapping("/me")
    @Operation(summary = "Usuario de la sesión", description = "Datos del usuario dueño del token de acceso.")
    @ApiResponse(responseCode = "200", description = "Datos del usuario")
    @ApiResponse(responseCode = "401", description = "Falta el token o no es válido")
    public ResponseEntity<UsuarioResponseDTO> me(Authentication autenticacion) {
        // getName() es el correo, que viene en el token (subject)
        return ResponseEntity.ok(authService.usuarioActual(autenticacion.getName()));
    }
}

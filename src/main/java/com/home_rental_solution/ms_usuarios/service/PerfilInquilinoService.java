package com.home_rental_solution.ms_usuarios.service;

import com.home_rental_solution.ms_usuarios.client.InquilinoClient;
import com.home_rental_solution.ms_usuarios.dto.PerfilInquilinoDTO;
import com.home_rental_solution.ms_usuarios.exception.ConflictoException;
import com.home_rental_solution.ms_usuarios.exception.ServicioNoDisponibleException;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// Cada cuenta INQUILINO tiene su perfil en MS-Inquilinos con el mismo correo.
// El correo es lo que une la cuenta con el perfil (punto B-12).
@Service
public class PerfilInquilinoService {

    // largo máximo del nombre en MS-Inquilinos
    private static final int MAXIMO_NOMBRE = 120;

    private final InquilinoClient inquilinoClient;

    @Autowired
    public PerfilInquilinoService(InquilinoClient inquilinoClient) {
        this.inquilinoClient = inquilinoClient;
    }

    public void crear(String nombre, String apellidos, String correo) {
        String nombreCompleto = (nombre + " " + apellidos).trim();
        if (nombreCompleto.length() > MAXIMO_NOMBRE) {
            nombreCompleto = nombreCompleto.substring(0, MAXIMO_NOMBRE);
        }
        try {
            inquilinoClient.crear(new PerfilInquilinoDTO(nombreCompleto, correo));
        } catch (FeignException.BadRequest e) {
            // MS-Inquilinos responde 400 si el correo ya tiene un perfil
            throw new ConflictoException("Ya existe un perfil de inquilino con ese correo");
        } catch (Exception e) {
            // MS-Inquilinos apagado o no registrado en Eureka: no se crea una cuenta sin perfil
            throw new ServicioNoDisponibleException(
                    "No se pudo crear el perfil de inquilino: MS-Inquilinos no responde. Intenta más tarde.");
        }
    }
}

package com.home_rental_solution.ms_usuarios.security;

import com.home_rental_solution.ms_usuarios.model.Rol;
import com.home_rental_solution.ms_usuarios.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Pruebas unitarias del servicio JWT (sin Spring ni base de datos)
class JwtServiceTest {

    private static final String SECRETO = "secreto-solo-para-las-pruebas-de-ms-usuarios-123456";

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(7L);
        usuario.setCorreo("camila.rojas@gmail.com");
        usuario.setRol(Rol.INQUILINO);
        return usuario;
    }

    @Test
    void tokenDeAcceso_llevaCorreoRolYTipo() {
        JwtService jwtService = new JwtService(SECRETO, 15, 7);

        Claims claims = jwtService.validar(jwtService.generarTokenAcceso(usuario()));

        assertEquals("camila.rojas@gmail.com", claims.getSubject());
        assertEquals("INQUILINO", claims.get("rol", String.class));
        assertEquals(JwtService.TIPO_ACCESO, claims.get("tipo", String.class));
        assertEquals(7L, ((Number) claims.get("idUsuario")).longValue());
    }

    @Test
    void tokenDeRenovacion_tieneSuPropioTipo() {
        JwtService jwtService = new JwtService(SECRETO, 15, 7);

        Claims claims = jwtService.validar(jwtService.generarTokenRenovacion(usuario()));

        assertEquals(JwtService.TIPO_RENOVACION, claims.get("tipo", String.class));
    }

    @Test
    void tokenFirmadoConOtraClave_esRechazado() {
        JwtService otroServidor = new JwtService("otra-clave-secreta-que-no-es-la-del-servicio-999", 15, 7);
        String tokenFalso = otroServidor.generarTokenAcceso(usuario());

        JwtService jwtService = new JwtService(SECRETO, 15, 7);

        assertThrows(JwtException.class, () -> jwtService.validar(tokenFalso));
    }

    @Test
    void tokenVencido_esRechazado() {
        // con -1 minutos el token nace vencido
        JwtService jwtService = new JwtService(SECRETO, -1, 7);
        String token = jwtService.generarTokenAcceso(usuario());

        assertThrows(ExpiredJwtException.class, () -> jwtService.validar(token));
    }
}

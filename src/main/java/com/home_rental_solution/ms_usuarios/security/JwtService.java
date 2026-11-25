package com.home_rental_solution.ms_usuarios.security;

import com.home_rental_solution.ms_usuarios.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

// Genera y verifica los tokens JWT, firmados con HMAC-SHA256 y una clave secreta.
@Service
public class JwtService {

    public static final String TIPO_ACCESO = "acceso";
    public static final String TIPO_RENOVACION = "renovacion";

    private final SecretKey clave;
    private final long minutosAcceso;
    private final long diasRenovacion;

    public JwtService(@Value("${jwt.secreto}") String secreto,
                      @Value("${jwt.minutos-acceso}") long minutosAcceso,
                      @Value("${jwt.dias-renovacion}") long diasRenovacion) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.minutosAcceso = minutosAcceso;
        this.diasRenovacion = diasRenovacion;
    }

    // Token corto: se envía en cada petición en la cabecera Authorization
    public String generarTokenAcceso(Usuario usuario) {
        return generar(usuario, TIPO_ACCESO, Duration.ofMinutes(minutosAcceso));
    }

    // Token largo: solo sirve para pedir un token de acceso nuevo en /auth/refresh
    public String generarTokenRenovacion(Usuario usuario) {
        return generar(usuario, TIPO_RENOVACION, Duration.ofDays(diasRenovacion));
    }

    private String generar(Usuario usuario, String tipo, Duration duracion) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(usuario.getCorreo())
                .claim("idUsuario", usuario.getIdUsuario())
                .claim("rol", usuario.getRol().name())
                .claim("tipo", tipo)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(duracion)))
                .signWith(clave)
                .compact();
    }

    // Revisa la firma y la vigencia. Si el token fue alterado o venció, lanza JwtException.
    public Claims validar(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long segundosAcceso() {
        return minutosAcceso * 60;
    }
}

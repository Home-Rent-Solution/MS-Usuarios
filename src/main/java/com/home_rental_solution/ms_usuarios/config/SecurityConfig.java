package com.home_rental_solution.ms_usuarios.config;

import com.home_rental_solution.ms_usuarios.repository.UsuarioRepository;
import com.home_rental_solution.ms_usuarios.security.FiltroJwt;
import com.home_rental_solution.ms_usuarios.security.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http, JwtService jwtService) throws Exception {
        http
                // API sin sesiones ni cookies: cada petición trae su token, así que CSRF no aplica
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // rutas públicas
                        .requestMatchers("/api/v1/auth/registro", "/api/v1/auth/login", "/api/v1/auth/refresh").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        // CRUD de usuarios: solo el administrador
                        .requestMatchers("/api/v1/usuarios/**").hasRole("ADMIN")
                        // todo lo demás (por ejemplo /api/v1/auth/me) pide un token válido
                        .anyRequest().authenticated())
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint((request, response, e) ->
                                responderError(response, 401, "Debes iniciar sesión: falta el token o no es válido"))
                        .accessDeniedHandler((request, response, e) ->
                                responderError(response, 403, "Tu rol no tiene permiso para esta acción")))
                .addFilterBefore(new FiltroJwt(jwtService), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Cifra las contraseñas con BCrypt (no se pueden descifrar, solo comparar)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Le dice a Spring Security cómo buscar un usuario por su correo para el login
    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository repository) {
        return correo -> repository.findByCorreo(correo)
                .map(usuario -> User.withUsername(usuario.getCorreo())
                        .password(usuario.getClave())
                        .roles(usuario.getRol().name())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    // Compara el correo y la contraseña del login con lo guardado en la base de datos
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuracion) throws Exception {
        return configuracion.getAuthenticationManager();
    }

    private static void responderError(HttpServletResponse response, int status, String mensaje) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"status\":" + status + ",\"mensaje\":\"" + mensaje + "\"}");
    }
}

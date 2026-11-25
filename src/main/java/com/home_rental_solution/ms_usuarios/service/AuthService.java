package com.home_rental_solution.ms_usuarios.service;

import com.home_rental_solution.ms_usuarios.dto.LoginRequestDTO;
import com.home_rental_solution.ms_usuarios.dto.RegistroRequestDTO;
import com.home_rental_solution.ms_usuarios.dto.TokenResponseDTO;
import com.home_rental_solution.ms_usuarios.dto.UsuarioResponseDTO;
import com.home_rental_solution.ms_usuarios.exception.ConflictoException;
import com.home_rental_solution.ms_usuarios.exception.RecursoNoEncontradoException;
import com.home_rental_solution.ms_usuarios.exception.TokenInvalidoException;
import com.home_rental_solution.ms_usuarios.model.Rol;
import com.home_rental_solution.ms_usuarios.model.Usuario;
import com.home_rental_solution.ms_usuarios.repository.UsuarioRepository;
import com.home_rental_solution.ms_usuarios.security.JwtService;
import com.home_rental_solution.ms_usuarios.util.ValidadorUsuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// Registro, inicio de sesión y renovación de tokens
@Service
public class AuthService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PerfilInquilinoService perfilInquilinoService;

    @Autowired
    public AuthService(UsuarioRepository repository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService,
                       PerfilInquilinoService perfilInquilinoService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.perfilInquilinoService = perfilInquilinoService;
    }

    // Crea la cuenta como INQUILINO y deja la sesión iniciada (devuelve los tokens)
    public TokenResponseDTO registrar(RegistroRequestDTO dto) {
        String correo = dto.getCorreo().trim().toLowerCase();
        String run = dto.getRun().trim().toUpperCase();
        ValidadorUsuario.validarRun(run);
        ValidadorUsuario.validarDominio(correo);
        if (repository.existsByCorreo(correo)) {
            throw new ConflictoException("El correo ya está registrado");
        }
        if (repository.existsByRun(run)) {
            throw new ConflictoException("El RUN ya está registrado");
        }

        // primero el perfil en MS-Inquilinos: si falla, no queda una cuenta sin perfil
        perfilInquilinoService.crear(dto.getNombre(), dto.getApellidos(), correo);

        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setNombre(dto.getNombre().trim());
        usuario.setApellidos(dto.getApellidos().trim());
        usuario.setCorreo(correo);
        usuario.setClave(passwordEncoder.encode(dto.getClave()));
        usuario.setRol(Rol.INQUILINO);
        usuario.setFechaNacimiento(dto.getFechaNacimiento());
        usuario.setRegion(dto.getRegion());
        usuario.setComuna(dto.getComuna());
        usuario.setDireccion(dto.getDireccion());
        return generarTokens(repository.save(usuario));
    }

    public TokenResponseDTO login(LoginRequestDTO dto) {
        String correo = dto.getCorreo().trim().toLowerCase();
        // Spring Security compara la contraseña con la cifrada en la base de datos.
        // Si el correo no existe o la contraseña no coincide, lanza BadCredentialsException (401).
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(correo, dto.getClave()));
        Usuario usuario = repository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        return generarTokens(usuario);
    }

    // Recibe el token de renovación y entrega tokens nuevos (el rol se lee otra vez de la base de datos)
    public TokenResponseDTO renovar(String tokenRenovacion) {
        Claims claims;
        try {
            claims = jwtService.validar(tokenRenovacion);
        } catch (JwtException | IllegalArgumentException e) {
            throw new TokenInvalidoException("El token de renovación no es válido o ya venció");
        }
        if (!JwtService.TIPO_RENOVACION.equals(claims.get("tipo", String.class))) {
            throw new TokenInvalidoException("Debes enviar el token de renovación, no el de acceso");
        }
        Usuario usuario = repository.findByCorreo(claims.getSubject())
                .orElseThrow(() -> new TokenInvalidoException("El usuario del token ya no existe"));
        return generarTokens(usuario);
    }

    public UsuarioResponseDTO usuarioActual(String correo) {
        return repository.findByCorreo(correo)
                .map(UsuarioService::aResponse)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    private TokenResponseDTO generarTokens(Usuario usuario) {
        return new TokenResponseDTO(
                jwtService.generarTokenAcceso(usuario),
                jwtService.generarTokenRenovacion(usuario),
                "Bearer",
                jwtService.segundosAcceso(),
                UsuarioService.aResponse(usuario)
        );
    }
}

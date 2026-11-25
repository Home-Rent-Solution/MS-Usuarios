package com.home_rental_solution.ms_usuarios.service;

import com.home_rental_solution.ms_usuarios.dto.UsuarioRequestDTO;
import com.home_rental_solution.ms_usuarios.dto.UsuarioResponseDTO;
import com.home_rental_solution.ms_usuarios.exception.ConflictoException;
import com.home_rental_solution.ms_usuarios.exception.RecursoNoEncontradoException;
import com.home_rental_solution.ms_usuarios.model.Rol;
import com.home_rental_solution.ms_usuarios.model.Usuario;
import com.home_rental_solution.ms_usuarios.repository.UsuarioRepository;
import com.home_rental_solution.ms_usuarios.util.ValidadorUsuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

// CRUD de usuarios que usa el administrador
@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final PerfilInquilinoService perfilInquilinoService;

    @Autowired
    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder,
                          PerfilInquilinoService perfilInquilinoService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.perfilInquilinoService = perfilInquilinoService;
    }

    public List<UsuarioResponseDTO> listar() {
        return repository.findAll().stream()
                .map(UsuarioService::aResponse)
                .toList();
    }

    public UsuarioResponseDTO obtener(Long id) {
        return aResponse(buscar(id));
    }

    public UsuarioResponseDTO crear(UsuarioRequestDTO dto) {
        if (dto.getClave() == null || dto.getClave().isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria al crear un usuario");
        }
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
        // los inquilinos también necesitan su perfil en MS-Inquilinos
        if (dto.getRol() == Rol.INQUILINO) {
            perfilInquilinoService.crear(dto.getNombre(), dto.getApellidos(), correo);
        }

        Usuario usuario = new Usuario();
        copiarDatos(dto, usuario, run, correo);
        usuario.setClave(passwordEncoder.encode(dto.getClave()));
        return aResponse(repository.save(usuario));
    }

    public UsuarioResponseDTO actualizar(Long id, UsuarioRequestDTO dto) {
        Usuario usuario = buscar(id);
        String correo = dto.getCorreo().trim().toLowerCase();
        String run = dto.getRun().trim().toUpperCase();
        ValidadorUsuario.validarRun(run);
        ValidadorUsuario.validarDominio(correo);
        // si cambia el correo o el RUN, no puede quedar repetido con otro usuario
        if (!correo.equals(usuario.getCorreo()) && repository.existsByCorreo(correo)) {
            throw new ConflictoException("El correo ya está registrado");
        }
        if (!run.equals(usuario.getRun()) && repository.existsByRun(run)) {
            throw new ConflictoException("El RUN ya está registrado");
        }

        copiarDatos(dto, usuario, run, correo);
        // la contraseña solo cambia si viene una nueva
        if (dto.getClave() != null && !dto.getClave().isBlank()) {
            usuario.setClave(passwordEncoder.encode(dto.getClave()));
        }
        return aResponse(repository.save(usuario));
    }

    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private Usuario buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con ID: " + id));
    }

    private void copiarDatos(UsuarioRequestDTO dto, Usuario usuario, String run, String correo) {
        usuario.setRun(run);
        usuario.setNombre(dto.getNombre().trim());
        usuario.setApellidos(dto.getApellidos().trim());
        usuario.setCorreo(correo);
        usuario.setRol(dto.getRol());
        usuario.setFechaNacimiento(dto.getFechaNacimiento());
        usuario.setRegion(dto.getRegion());
        usuario.setComuna(dto.getComuna());
        usuario.setDireccion(dto.getDireccion());
    }

    // Entidad -> respuesta (sin la contraseña). También la usa AuthService.
    public static UsuarioResponseDTO aResponse(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getIdUsuario(),
                usuario.getRun(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getCorreo(),
                usuario.getRol(),
                usuario.getFechaNacimiento(),
                usuario.getRegion(),
                usuario.getComuna(),
                usuario.getDireccion()
        );
    }
}

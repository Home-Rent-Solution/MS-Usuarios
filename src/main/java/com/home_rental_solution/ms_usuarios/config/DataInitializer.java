package com.home_rental_solution.ms_usuarios.config;

import com.home_rental_solution.ms_usuarios.model.Rol;
import com.home_rental_solution.ms_usuarios.model.Usuario;
import com.home_rental_solution.ms_usuarios.repository.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Crea un usuario de prueba por rol, solo si todavía no existen
@Slf4j
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String correoAdmin;
    private final String claveAdmin;

    @Autowired
    public DataInitializer(UsuarioRepository repository, PasswordEncoder passwordEncoder,
                           @Value("${admin.correo}") String correoAdmin,
                           @Value("${admin.clave}") String claveAdmin) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.correoAdmin = correoAdmin;
        this.claveAdmin = claveAdmin;
    }

    @Override
    public void run(String... args) {
        // el administrador sale de application.yml (el mismo usuario de prueba del frontend)
        crearSiNoExiste("111111111", "Administrador", "Home Rent", correoAdmin, claveAdmin, Rol.ADMIN);
        // mismas personas que el anfitrión 1 de MS-Anfitriones y los inquilinos 1, 2 y 3 de MS-Inquilinos (mismo correo)
        crearSiNoExiste("123456785", "Victor", "Urra", "anfitrion@duoc.cl", "anfitrion1", Rol.ANFITRION);
        crearSiNoExiste("222222222", "Pedro", "Gonzalez", "inquilino@duoc.cl", "inquilino1", Rol.INQUILINO);
        crearSiNoExiste("152345674", "Camila", "Rojas", "camila.rojas@gmail.com", "camila1", Rol.INQUILINO);
        crearSiNoExiste("163456788", "Matias", "Silva", "matias.silva@gmail.com", "matias1", Rol.INQUILINO);
    }

    private void crearSiNoExiste(String run, String nombre, String apellidos,
                                 String correo, String clave, Rol rol) {
        if (repository.existsByCorreo(correo)) {
            return;
        }
        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setNombre(nombre);
        usuario.setApellidos(apellidos);
        usuario.setCorreo(correo);
        usuario.setClave(passwordEncoder.encode(clave));
        usuario.setRol(rol);
        repository.save(usuario);
        log.info(">>> DataInitializer: usuario de prueba creado ({})", rol);
    }
}

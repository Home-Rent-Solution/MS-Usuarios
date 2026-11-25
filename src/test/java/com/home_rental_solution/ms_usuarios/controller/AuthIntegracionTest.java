package com.home_rental_solution.ms_usuarios.controller;

import com.home_rental_solution.ms_usuarios.client.InquilinoClient;
import com.home_rental_solution.ms_usuarios.util.ValidadorUsuario;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Pruebas de integración: levantan la aplicación completa (con Spring Security)
// sobre una base H2 en memoria y llaman a los endpoints como lo haría el frontend.
@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegracionTest {

    // usuarios que crea el DataInitializer (el admin sale del application.yml de pruebas)
    private static final String ADMIN = "admin.pruebas@duoc.cl";
    private static final String CLAVE_ADMIN = "admin123";
    private static final String INQUILINO = "inquilino@duoc.cl";
    private static final String CLAVE_INQUILINO = "inquilino1";

    @Autowired
    private MockMvc mockMvc;

    // MS-Inquilinos no corre en las pruebas: se reemplaza por un simulador
    @MockitoBean
    private InquilinoClient inquilinoClient;

    // RUN válido a partir de un cuerpo de 8 dígitos
    private String run(String cuerpo) {
        return cuerpo + ValidadorUsuario.calcularDigitoVerificador(cuerpo);
    }

    private String registro(String run, String correo) {
        return """
                {"run":"%s","nombre":"Camila","apellidos":"Rojas","correo":"%s","clave":"clave1"}
                """.formatted(run, correo);
    }

    // Inicia sesión y devuelve la respuesta completa (tokens y usuario)
    private String login(String correo, String clave) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"%s\",\"clave\":\"%s\"}".formatted(correo, clave)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private String tokenAcceso(String correo, String clave) throws Exception {
        return JsonPath.read(login(correo, clave), "$.tokenAcceso");
    }

    // ===== Registro =====

    @Test
    void registro_creaUnInquilinoYDevuelveTokens() throws Exception {
        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro(run("30000001"), "camila.registro@gmail.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tokenAcceso").isNotEmpty())
                .andExpect(jsonPath("$.tokenRenovacion").isNotEmpty())
                .andExpect(jsonPath("$.usuario.rol").value("INQUILINO"))
                .andExpect(jsonPath("$.usuario.clave").doesNotExist());
    }

    @Test
    void registro_conCorreoDeOtroDominio_responde400() throws Exception {
        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro(run("30000002"), "camila@yahoo.com")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registro_conDigitoVerificadorIncorrecto_responde400() throws Exception {
        // el dígito verificador de 12345678 es 5, no 9
        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro("123456789", "camila.run@gmail.com")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registro_conCorreoRepetido_responde409() throws Exception {
        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro(run("30000003"), INQUILINO)))
                .andExpect(status().isConflict());
    }

    // ===== Login =====

    @Test
    void login_conClaveIncorrecta_responde401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"%s\",\"clave\":\"incorrecta\"}".formatted(ADMIN)))
                .andExpect(status().isUnauthorized());
    }

    // ===== Rutas protegidas =====

    @Test
    void me_sinToken_responde401() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void me_conToken_devuelveAlUsuarioDeLaSesion() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + tokenAcceso(INQUILINO, CLAVE_INQUILINO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value(INQUILINO))
                .andExpect(jsonPath("$.rol").value("INQUILINO"));
    }

    @Test
    void usuarios_conTokenDeInquilino_responde403() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + tokenAcceso(INQUILINO, CLAVE_INQUILINO)))
                .andExpect(status().isForbidden());
    }

    @Test
    void usuarios_conTokenDeAdmin_listaLosUsuarios() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + tokenAcceso(ADMIN, CLAVE_ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].correo").exists())
                .andExpect(jsonPath("$[0].clave").doesNotExist());
    }

    @Test
    void admin_puedeCrearUnAnfitrion() throws Exception {
        String nuevo = """
                {"run":"%s","nombre":"Jenny","apellidos":"Salamanca","correo":"jenny.prueba@gmail.com",
                 "clave":"clave1","rol":"ANFITRION"}
                """.formatted(run("30000004"));
        mockMvc.perform(post("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + tokenAcceso(ADMIN, CLAVE_ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("ANFITRION"));
    }

    // ===== Renovación del token =====

    @Test
    void refresh_conTokenDeRenovacion_entregaTokensNuevos() throws Exception {
        String renovacion = JsonPath.read(login(INQUILINO, CLAVE_INQUILINO), "$.tokenRenovacion");

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tokenRenovacion\":\"%s\"}".formatted(renovacion)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenAcceso").isNotEmpty());
    }

    @Test
    void refresh_conTokenDeAcceso_responde401() throws Exception {
        String acceso = tokenAcceso(INQUILINO, CLAVE_INQUILINO);

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tokenRenovacion\":\"%s\"}".formatted(acceso)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenDeRenovacion_noSirveParaEntrarALasRutas() throws Exception {
        String renovacion = JsonPath.read(login(INQUILINO, CLAVE_INQUILINO), "$.tokenRenovacion");

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + renovacion))
                .andExpect(status().isUnauthorized());
    }

    // ===== Perfil en MS-Inquilinos (B-12) =====

    @Test
    void registro_creaElPerfilDelInquilinoConElMismoCorreo() throws Exception {
        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro(run("30000005"), "camila.perfil@gmail.com")))
                .andExpect(status().isCreated());

        verify(inquilinoClient).crear(argThat(perfil ->
                perfil.getEmail().equals("camila.perfil@gmail.com")
                        && perfil.getNombre().equals("Camila Rojas")));
    }

    @Test
    void registro_siMsInquilinosNoResponde_responde503YNoCreaLaCuenta() throws Exception {
        doThrow(new RuntimeException("MS-Inquilinos apagado")).when(inquilinoClient).crear(any());

        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro(run("30000006"), "camila.caido@gmail.com")))
                .andExpect(status().isServiceUnavailable());

        // la cuenta no quedó creada: no puede iniciar sesión
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"camila.caido@gmail.com\",\"clave\":\"clave1\"}"))
                .andExpect(status().isUnauthorized());
    }
}

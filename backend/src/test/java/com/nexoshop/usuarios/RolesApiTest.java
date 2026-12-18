package com.nexoshop.usuarios;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.nexoshop.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

// Lección 35 · RF-17: los roles los asigna un administrador, con cuentas y tokens reales
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class RolesApiTest {

    static final String CONTRASENA = "Una-clave-de-prueba-35";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    long ana;

    @BeforeEach
    void cuentas() throws Exception {
        jdbc.update("DELETE FROM usuario");
        jdbc.update("DELETE FROM existencia");
        jdbc.update("DELETE FROM producto");
        jdbc.update("DELETE FROM categoria");
        enviar("registro", "duena");
        enviar("registro", "ana");
        // El primer administrador se nombra en la base (docs/seguridad/permisos.md)
        jdbc.update("UPDATE usuario SET rol = 'administrador' WHERE usuario = 'duena'");
        ana = jdbc.queryForObject("SELECT id FROM usuario WHERE usuario = 'ana'", Long.class);
    }

    ResultActions enviar(String ruta, String usuario) throws Exception {
        return mvc.perform(post("/api/auth/" + ruta).contentType(MediaType.APPLICATION_JSON)
                .content("{\"usuario\":\"" + usuario + "\",\"contrasena\":\"" + CONTRASENA + "\"}"));
    }

    String token(String usuario) throws Exception {
        return JsonPath.read(enviar("login", usuario).andReturn().getResponse().getContentAsString(), "$.token");
    }

    ResultActions cambiarRol(long id, String rol, String token) throws Exception {
        return mvc.perform(put("/api/usuarios/" + id + "/rol").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"rol\":\"" + rol + "\"}"));
    }

    ResultActions crearCategoria(String nombre, String token) throws Exception {
        return mvc.perform(post("/api/catalogo/categorias").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"" + nombre + "\"}"));
    }

    @Test
    void laAdministradoraCambiaElRol() throws Exception {
        cambiarRol(ana, "operador", token("duena")).andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("operador"));
    }

    // En el borrador, esto respondía 200: @PreAuthorize sin @EnableMethodSecurity no hace nada
    @Test
    void unaClienteNoSePuedeHacerAdministradora() throws Exception {
        cambiarRol(ana, "administrador", token("ana")).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("No tienes permiso"));
    }

    @Test
    void unRolQueNoExisteResponde400YUnaCuentaQueNoExiste404() throws Exception {
        cambiarRol(ana, "ADMINISTRADOR", token("duena")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.rol").value("debe ser cliente, operador o administrador"));
        cambiarRol(999999, "operador", token("duena")).andExpect(status().isNotFound());
    }

    // Decisión documentada: el rol viaja en el token, así que el cambio vale desde el próximo inicio de sesión
    @Test
    void elTokenViejoConservaElRolHastaQueVence() throws Exception {
        String duena = token("duena");
        cambiarRol(ana, "administrador", duena);
        String viejo = token("ana");
        cambiarRol(ana, "cliente", duena).andExpect(status().isOk());
        crearCategoria("Con el token viejo", viejo).andExpect(status().isCreated());
        crearCategoria("Con el token nuevo", token("ana")).andExpect(status().isForbidden());
    }
}

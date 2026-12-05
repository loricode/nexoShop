package com.nexoshop.catalogo;

import com.nexoshop.catalogo.internal.Producto;
import com.nexoshop.catalogo.internal.ProductoRepositorio;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.nexoshop.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

// Tareas 5.1 a 5.3 (D2, D3, RF-18): el endpoint público
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CatalogoControladorTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ProductoRepositorio repositorio;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void datos() {
        jdbc.update("DELETE FROM existencia");
        repositorio.deleteAll();
        Producto camiseta = repositorio.save(new Producto("Camiseta Azul"));
        jdbc.update("INSERT INTO existencia (producto_id, unidades) VALUES (?, 3)", camiseta.getId());
    }

    // Tarea 5.1 · escenario "Ningún producto coincide": 200 con []
    @Test
    void ningunProductoCoincide() throws Exception {
        mvc.perform(get("/api/catalogo/productos").param("nombre", "xyz"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    // Tarea 5.2 (D3): trae id, nombre y disponible; no trae existencias
    @Test
    void laRespuestaNoTraeExistencias() throws Exception {
        mvc.perform(get("/api/catalogo/productos").param("nombre", "camiseta azul"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").isNumber())
                .andExpect(jsonPath("$[0].nombre").value("Camiseta Azul"))
                .andExpect(jsonPath("$[0].disponible").value(true))
                .andExpect(jsonPath("$[0].existencias").doesNotExist());
    }

    // Tarea 5.3 · escenario "Búsqueda sin sesión": sin credenciales, 200
    @Test
    void busquedaSinSesion() throws Exception {
        mvc.perform(get("/api/catalogo/productos").param("nombre", "camiseta azul"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Camiseta Azul"))
                .andExpect(jsonPath("$[0].disponible").value(true));
    }
}

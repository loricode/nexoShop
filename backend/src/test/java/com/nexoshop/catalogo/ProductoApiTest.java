package com.nexoshop.catalogo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nexoshop.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

// Lección 32: la API de productos y categorías (RF-19), con PostgreSQL real
// Lección 34: escribir en el catálogo pide sesión; aquí se prueba la API, la seguridad está en AuthApiTest
@WithMockUser(roles = "administrador")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ProductoApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    long cafe;

    @BeforeEach
    void datos() {
        jdbc.update("DELETE FROM existencia");
        jdbc.update("DELETE FROM producto");
        jdbc.update("DELETE FROM categoria");
        cafe = jdbc.queryForObject("INSERT INTO categoria (nombre) VALUES ('Café') RETURNING id", Long.class);
    }

    long crearProducto(String nombre) {
        return jdbc.queryForObject("INSERT INTO producto (nombre, precio, categoria_id) VALUES (?, 21450.10, ?) RETURNING id",
                Long.class, nombre, cafe);
    }

    @Test
    void crearResponde201ConLocation() throws Exception {
        mvc.perform(post("/api/catalogo/productos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Café de Huila 250 g\",\"precio\":21450.10,\"categoriaId\":" + cafe + "}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.matchesPattern(".*/api/catalogo/productos/\\d+")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.precio").value(21450.10))
                .andExpect(jsonPath("$.categoria.nombre").value("Café"));
    }

    // El cliente no decide el id: un "id" en el cuerpo se ignora y no pisa otro producto
    @Test
    void elIdDelCuerpoSeIgnora() throws Exception {
        long existente = crearProducto("Café de Nariño 500 g");
        mvc.perform(post("/api/catalogo/productos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + existente + ",\"nombre\":\"Camiseta Roja\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/catalogo/productos/" + existente))
                .andExpect(jsonPath("$.nombre").value("Café de Nariño 500 g"));
    }

    @Test
    void obtenerUnoQueNoExisteResponde404() throws Exception {
        mvc.perform(get("/api/catalogo/productos/999999")).andExpect(status().isNotFound());
    }

    // Con categoría (LAZY) y open-in-view=false: la respuesta se arma en el servicio, sin "no session"
    @Test
    void listarPorPaginasOrdenadoPorNombre() throws Exception {
        crearProducto("Panela 1 kg");
        crearProducto("Café de Huila 250 g");
        crearProducto("Café de Nariño 500 g");
        mvc.perform(get("/api/catalogo/productos").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido.length()").value(2))
                .andExpect(jsonPath("$.contenido[0].nombre").value("Café de Huila 250 g"))
                .andExpect(jsonPath("$.contenido[0].categoria.nombre").value("Café"))
                .andExpect(jsonPath("$.totalElementos").value(3))
                .andExpect(jsonPath("$.totalPaginas").value(2));
    }

    @Test
    void nuncaMasDeCienPorPagina() throws Exception {
        mvc.perform(get("/api/catalogo/productos").param("size", "5000"))
                .andExpect(jsonPath("$.tamano").value(100));
    }

    // RF-19: los productos de una categoría
    @Test
    void listarPorCategoria() throws Exception {
        crearProducto("Café de Huila 250 g");
        jdbc.update("INSERT INTO producto (nombre) VALUES ('Camiseta Azul')");
        mvc.perform(get("/api/catalogo/productos").param("categoria", String.valueOf(cafe)))
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.contenido[0].nombre").value("Café de Huila 250 g"));
    }

    @Test
    void reemplazarResponde200y404() throws Exception {
        long id = crearProducto("Café de Huila 250 g");
        String cuerpo = "{\"nombre\":\"Café de Huila 500 g\",\"precio\":39900.00,\"categoriaId\":" + cafe + "}";
        mvc.perform(put("/api/catalogo/productos/" + id).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Café de Huila 500 g"));
        mvc.perform(put("/api/catalogo/productos/999999").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminarResponde204yDespues404() throws Exception {
        long id = crearProducto("Café de Huila 250 g");
        mvc.perform(delete("/api/catalogo/productos/" + id)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/catalogo/productos/" + id)).andExpect(status().isNotFound());
    }

    // La búsqueda de la lección 22 no cambia: sigue devolviendo una lista
    @Test
    void laBusquedaPorNombreSigueIgual() throws Exception {
        crearProducto("Café de Huila 250 g");
        mvc.perform(get("/api/catalogo/productos").param("nombre", "huila"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Café de Huila 250 g"))
                .andExpect(jsonPath("$[0].disponible").value(false));
    }

    @Test
    void categoriasCrearListarYEliminar() throws Exception {
        mvc.perform(post("/api/catalogo/categorias").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Panela\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.nombre").value("Panela"));
        mvc.perform(get("/api/catalogo/categorias"))
                .andExpect(jsonPath("$[0].nombre").value("Café"))
                .andExpect(jsonPath("$[1].nombre").value("Panela"))
                .andExpect(jsonPath("$[0].productos").doesNotExist());
        mvc.perform(get("/api/catalogo/categorias/" + cafe)).andExpect(status().isOk());
        mvc.perform(delete("/api/catalogo/categorias/" + cafe)).andExpect(status().isNoContent());
        mvc.perform(get("/api/catalogo/categorias/" + cafe)).andExpect(status().isNotFound());
    }
}

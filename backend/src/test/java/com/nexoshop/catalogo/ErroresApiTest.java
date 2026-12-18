package com.nexoshop.catalogo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

// Lección 33: todos los errores con la misma forma (ProblemDetail, RFC 9457) y el código correcto
// Lección 34: escribir en el catálogo pide sesión; aquí se prueba la API, la seguridad está en AuthApiTest
@WithMockUser(roles = "administrador")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ErroresApiTest {

    static final String PRODUCTOS = "/api/catalogo/productos";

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

    ResultActions enviar(String ruta, String cuerpo) throws Exception {
        return mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    @Test
    void sinNombreResponde400ConElCampo() throws Exception {
        enviar(PRODUCTOS, "{\"precio\":21450.10}")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Datos no válidos"))
                .andExpect(jsonPath("$.errores.nombre").value("es obligatorio"));
    }

    // @NotNull dejaba pasar "   ": @NotBlank no
    @Test
    void unNombreDeSoloEspaciosNoEntra() throws Exception {
        enviar(PRODUCTOS, "{\"nombre\":\"   \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").value("es obligatorio"));
        org.assertj.core.api.Assertions.assertThat(jdbc.queryForObject("SELECT count(*) FROM producto", Long.class)).isZero();
    }

    @Test
    void variosCamposMalosSeRespondenJuntos() throws Exception {
        enviar(PRODUCTOS, "{\"nombre\":\"" + "x".repeat(201) + "\",\"precio\":-5000}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").value("admite hasta 200 caracteres"))
                .andExpect(jsonPath("$.errores.precio").value("no puede ser negativo"));
    }

    @Test
    void unaCategoriaQueNoExisteResponde400() throws Exception {
        enviar(PRODUCTOS, "{\"nombre\":\"Café de Huila 250 g\",\"categoriaId\":99}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("La categoría 99 no existe"));
    }

    // El mensaje interno de Jackson no sale de la API
    @Test
    void unJsonRotoResponde400SinDetallesInternos() throws Exception {
        enviar(PRODUCTOS, "{\"nombre\":\"Café\",")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("El cuerpo no se pudo leer: debe ser JSON y cada campo, del tipo correcto"));
    }

    @Test
    void loQueNoExisteResponde404ConMensaje() throws Exception {
        mvc.perform(get(PRODUCTOS + "/999999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("El producto 999999 no existe"));
    }

    // La llave foránea decide; la respuesta es 409 sin SQL ni nombres de tablas
    @Test
    void unaCategoriaConProductosNoSeBorra() throws Exception {
        jdbc.update("INSERT INTO producto (nombre, categoria_id) VALUES ('Café de Huila 250 g', ?)", cafe);
        mvc.perform(delete("/api/catalogo/categorias/" + cafe))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("La categoría " + cafe + " tiene productos: muévelos antes de eliminarla"));
    }

    @Test
    void unProductoConExistenciasNoSeBorra() throws Exception {
        long id = jdbc.queryForObject("INSERT INTO producto (nombre) VALUES ('Panela 1 kg') RETURNING id", Long.class);
        jdbc.update("INSERT INTO existencia (producto_id, unidades) VALUES (?, 3)", id);
        mvc.perform(delete(PRODUCTOS + "/" + id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("El producto " + id + " tiene existencias o pedidos: no se puede eliminar"));
    }

    @Test
    void unaCategoriaRepetidaResponde409() throws Exception {
        enviar("/api/catalogo/categorias", "{\"nombre\":\"Café\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ya existe la categoría Café"));
    }
}

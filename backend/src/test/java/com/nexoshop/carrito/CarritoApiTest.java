package com.nexoshop.carrito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nexoshop.TestcontainersConfiguration;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

// Lección 36 · HU-02 y RF-03 a RF-05, con PostgreSQL real: hay 3 camisetas azules
@WithMockUser(roles = "cliente")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CarritoApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    long camiseta;
    long sinPrecio;

    @BeforeEach
    void datos() {
        jdbc.update("DELETE FROM existencia");
        jdbc.update("DELETE FROM producto");
        camiseta = producto("Camiseta Azul", "21450.10", 3);
        sinPrecio = producto("Camiseta Verde", null, 3);
    }

    long producto(String nombre, String precio, int unidades) {
        long id = jdbc.queryForObject("INSERT INTO producto (nombre, precio) VALUES (?, ?::numeric) RETURNING id",
                Long.class, nombre, precio);
        jdbc.update("INSERT INTO existencia (producto_id, unidades) VALUES (?, ?)", id, unidades);
        return id;
    }

    String linea(long id, Object cantidad) {
        return "{\"productoId\":" + id + ",\"cantidad\":" + cantidad + "}";
    }

    ResultActions calcular(String... lineas) throws Exception {
        return mvc.perform(post("/api/carrito").contentType(MediaType.APPLICATION_JSON)
                .content("{\"productos\":[" + String.join(",", lineas) + "]}"));
    }

    // CA-1 y CA-4. Se compara el texto: 64350.30 exacto, no 64350.299999999996
    @Test
    void ponePreciosYSumaConExactitud() throws Exception {
        calcular(linea(camiseta, 3)).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("\"subtotal\":64350.30}")))
                .andExpect(jsonPath("$.productos[0].nombre").value("Camiseta Azul"))
                .andExpect(jsonPath("$.productos[0].precioUnitario").value(21450.10));
    }

    // En el borrador, el precio lo mandaba el navegador
    @Test
    void elPrecioDelCuerpoSeIgnora() throws Exception {
        calcular("{\"productoId\":" + camiseta + ",\"cantidad\":1,\"precio\":1}").andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotal").value(21450.10));
    }

    // CA-2
    @Test
    void siNoAlcanzanAvisaCuantasHay() throws Exception {
        calcular(linea(camiseta, 4)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.avisos[0].aviso").value("Disponibles: 3"));
    }

    // CA-3: 2 que ya estaban y otras 2, en dos líneas del mismo producto
    @Test
    void elProductoRepetidoSeSumaAntesDeRevisar() throws Exception {
        calcular(linea(camiseta, 2), linea(camiseta, 2)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.avisos[0].aviso").value("Disponibles: 3"));
        calcular(linea(camiseta, 1), linea(camiseta, 2)).andExpect(status().isOk())
                .andExpect(jsonPath("$.productos.length()").value(1))
                .andExpect(jsonPath("$.productos[0].cantidad").value(3));
    }

    // 2147483647 + 2147483647 en int da -2, que siempre "alcanza"
    @Test
    void dosCantidadesEnormesNoSeVuelvenNegativas() throws Exception {
        calcular(linea(camiseta, Integer.MAX_VALUE), linea(camiseta, Integer.MAX_VALUE)).andExpect(status().isConflict());
    }

    // CA-5, RF-05
    @ParameterizedTest
    @ValueSource(strings = {"0", "-2", "1.5", "null"})
    void unaCantidadMenorQue1OConDecimalesResponde400(String cantidad) throws Exception {
        calcular(linea(camiseta, cantidad)).andExpect(status().isBadRequest());
    }

    @Test
    void avisaDeTodosLosProductosALaVez() throws Exception {
        calcular(linea(camiseta, 4), linea(sinPrecio, 1), linea(999999, 1)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.avisos[*].aviso").value(Matchers.contains(
                        "Disponibles: 3", "Todavía no tiene precio", "Este producto ya no está disponible")));
    }

    @Test
    void unCarritoVacioCuesta0() throws Exception {
        calcular().andExpect(status().isOk()).andExpect(jsonPath("$.subtotal").value(0));
    }

    // RF-03: calcular no aparta. Dos clientes pueden tener las mismas unidades en su carrito
    @Test
    void calcularNoApartaUnidades() throws Exception {
        calcular(linea(camiseta, 3)).andExpect(status().isOk());
        calcular(linea(camiseta, 3)).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("SELECT unidades FROM existencia WHERE producto_id = ?", Integer.class, camiseta))
                .isEqualTo(3);
    }
}

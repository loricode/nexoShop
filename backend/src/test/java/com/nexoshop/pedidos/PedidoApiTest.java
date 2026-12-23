package com.nexoshop.pedidos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nexoshop.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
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

// Lección 37 · HU-03, HU-05 y HU-06 (RF-06, RF-07, RF-09, RF-10), con PostgreSQL real.
// Hay 3 camisetas azules a $21.450,10; la camiseta verde no tiene existencias; la roja no tiene precio.
@WithMockUser(username = "ana", roles = "cliente")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PedidoApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    long azul;
    long verde;
    long roja;

    @BeforeEach
    void datos() {
        limpiar();
        jdbc.update("DELETE FROM existencia");
        jdbc.update("DELETE FROM producto");
        for (String[] u : new String[][] {{"ana", "cliente"}, {"carla", "cliente"}, {"beto", "operador"}})
            jdbc.update("INSERT INTO usuario (usuario, hash_contrasena, rol) VALUES (?, '{noop}x', ?)", u[0], u[1]);
        azul = producto("Camiseta Azul", "21450.10", 3);
        verde = producto("Camiseta Verde", "19900", 0);
        roja = producto("Camiseta Roja", null, 3);
    }

    // Otras pruebas borran productos: sin esto, las líneas de pedido se lo impedirían (llave foránea sin CASCADE)
    @AfterEach
    void limpiar() {
        jdbc.update("DELETE FROM pago");
        jdbc.update("DELETE FROM linea_pedido");
        jdbc.update("DELETE FROM pedido");
        jdbc.update("DELETE FROM usuario WHERE usuario IN ('ana', 'carla', 'beto')");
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

    ResultActions confirmar(String ruta, String... lineas) throws Exception {
        return mvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON)
                .content("{\"productos\":[" + String.join(",", lineas) + "]}"));
    }

    int unidades(long id) {
        return jdbc.queryForObject("SELECT unidades FROM existencia WHERE producto_id = ?", Integer.class, id);
    }

    int pedidos() {
        return jdbc.queryForObject("SELECT count(*) FROM pedido", Integer.class);
    }

    // HU-03 CA-1
    @Test
    void confirmarApartaYQuedaPendienteDePago() throws Exception {
        confirmar("/api/pedidos", linea(azul, 2)).andExpect(status().isCreated())
                .andExpect(header().string("Location", Matchers.matchesPattern("/api/pedidos/\\d+")))
                .andExpect(jsonPath("$.canal").value("web"))
                .andExpect(jsonPath("$.estado").value("pendiente_pago"))
                .andExpect(content().string(Matchers.containsString("\"subtotal\":42900.20}")));
        assertThat(unidades(azul)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT u.usuario FROM pedido p JOIN usuario u ON u.id = p.usuario_id", String.class))
                .isEqualTo("ana");
    }

    // RF-07, todo o nada: en el borrador, la azul quedaba apartada y el pedido a medias
    @Test
    void siUnProductoNoAlcanzaNoSeApartaNinguno() throws Exception {
        confirmar("/api/pedidos", linea(azul, 2), linea(verde, 1)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.avisos.length()").value(1))
                .andExpect(jsonPath("$.avisos[0].aviso").value("Este producto ya no está disponible"));
        assertThat(unidades(azul)).isEqualTo(3);
        assertThat(pedidos()).isZero();
    }

    @Test
    void siNoAlcanzaAvisaCuantasHay() throws Exception {
        confirmar("/api/pedidos", linea(azul, 4)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.avisos[0].aviso").value("Disponibles: 3"));
    }

    // Sin precio o sin producto: no se aparta nada
    @Test
    void sinPrecioOSinProductoNoSeConfirma() throws Exception {
        confirmar("/api/pedidos", linea(azul, 1), linea(roja, 1), linea(999999, 1)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.avisos[*].aviso").value(Matchers.contains(
                        "Todavía no tiene precio", "Este producto ya no está disponible")));
        assertThat(unidades(azul)).isEqualTo(3);
        assertThat(pedidos()).isZero();
    }

    // En el borrador: 500 por la llave (pedido_id, producto_id) y las dos unidades apartadas
    @Test
    void elProductoRepetidoEsUnaSolaLinea() throws Exception {
        confirmar("/api/pedidos", linea(azul, 1), linea(azul, 1)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.productos.length()").value(1))
                .andExpect(jsonPath("$.productos[0].cantidad").value(2));
        assertThat(unidades(azul)).isEqualTo(1);
    }

    // RF-05. En el borrador, -2 SUMABA dos unidades al inventario
    @ParameterizedTest
    @ValueSource(strings = {"0", "-2", "1.5", "null"})
    void unaCantidadMenorQue1OConDecimalesResponde400(String cantidad) throws Exception {
        confirmar("/api/pedidos", linea(azul, cantidad)).andExpect(status().isBadRequest());
        assertThat(unidades(azul)).isEqualTo(3);
    }

    @Test
    void unPedidoSinProductosResponde400() throws Exception {
        confirmar("/api/pedidos").andExpect(status().isBadRequest());
    }

    // El canal, el estado y el precio del cuerpo se ignoran: los pone el servidor
    @Test
    void elCuerpoNoEligeCanalNiEstadoNiPrecio() throws Exception {
        mvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(
                        "{\"canal\":\"mostrador\",\"estado\":\"pagado\",\"productos\":[{\"productoId\":" + azul
                                + ",\"cantidad\":1,\"precio\":1}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.canal").value("web"))
                .andExpect(jsonPath("$.estado").value("pendiente_pago"))
                .andExpect(jsonPath("$.subtotal").value(21450.10));
    }

    // El precio de ese día: si la dueña lo cambia después, el pedido no cambia
    @Test
    void elPedidoGuardaElPrecioDeEseDia() throws Exception {
        String id = id(confirmar("/api/pedidos", linea(azul, 2)));
        jdbc.update("UPDATE producto SET precio = 25000 WHERE id = ?", azul);
        mvc.perform(get("/api/pedidos/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.productos[0].precioUnitario").value(21450.10))
                .andExpect(jsonPath("$.subtotal").value(42900.20));
    }

    // HU-06 CA-1
    @Test
    @WithMockUser(username = "beto", roles = "operador")
    void whatsappApartaYQuedaPendienteDePago() throws Exception {
        confirmar("/api/pedidos/whatsapp", linea(azul, 2)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.canal").value("whatsapp"))
                .andExpect(jsonPath("$.estado").value("pendiente_pago"));
        assertThat(unidades(azul)).isEqualTo(1);
    }

    // HU-05 CA-1 y CA-2: la venta del mostrador descuenta, y la última ya no se puede pedir en línea (HU-03 CA-2)
    @Test
    void laVentaDelMostradorDescuentaYQuedaPagada() throws Exception {
        mvc.perform(post("/api/pedidos/mostrador").with(operador()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productos\":[" + linea(azul, 3) + "]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.canal").value("mostrador"))
                .andExpect(jsonPath("$.estado").value("pagado"));
        assertThat(unidades(azul)).isZero();
        confirmar("/api/pedidos", linea(azul, 1)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.avisos[0].aviso").value("Este producto ya no está disponible"));
    }

    // Datos propios: el pedido de Ana no existe para Carla (404, no 403); el operador sí lo ve
    @Test
    void cadaClienteVeSoloSusPedidos() throws Exception {
        String id = id(confirmar("/api/pedidos", linea(azul, 1)));
        mvc.perform(get("/api/pedidos/" + id)).andExpect(status().isOk());
        mvc.perform(get("/api/pedidos/" + id).with(cliente("carla"))).andExpect(status().isNotFound());
        mvc.perform(get("/api/pedidos/" + id).with(operador())).andExpect(status().isOk())
                .andExpect(jsonPath("$.productos[0].nombre").value("Camiseta Azul"));
    }

    String id(ResultActions creado) throws Exception {
        return JsonPath.read(creado.andReturn().getResponse().getContentAsString(), "$.id").toString();
    }

    static org.springframework.test.web.servlet.request.RequestPostProcessor operador() {
        return org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("beto")
                .roles("operador");
    }

    static org.springframework.test.web.servlet.request.RequestPostProcessor cliente(String nombre) {
        return org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user(nombre)
                .roles("cliente");
    }
}

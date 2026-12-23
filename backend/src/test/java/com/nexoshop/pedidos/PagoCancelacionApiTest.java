package com.nexoshop.pedidos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.nexoshop.TestcontainersConfiguration;
import com.nexoshop.pagos.internal.PasarelaSimulada;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

// Lección 38 · HU-07 (RF-11, RF-12) y HU-04 (RF-08), con las respuestas de P5 y P12. PostgreSQL real.
// Hay 3 camisetas azules a $21.450,10. Ana y Carla son clientes; Beto, operador.
@WithMockUser(username = "ana", roles = "cliente")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ExtendWith(OutputCaptureExtension.class)
class PagoCancelacionApiTest {

    static final String APRUEBA = "4242 4242 4242 4242";
    static final String RECHAZA = "4000 0000 0000 0002";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    PasarelaSimulada pasarela;

    long azul;

    @BeforeEach
    void datos() {
        limpiar();
        jdbc.update("DELETE FROM existencia");
        jdbc.update("DELETE FROM producto");
        for (String[] u : new String[][] {{"ana", "cliente"}, {"carla", "cliente"}, {"beto", "operador"}})
            jdbc.update("INSERT INTO usuario (usuario, hash_contrasena, rol) VALUES (?, '{noop}x', ?)", u[0], u[1]);
        azul = jdbc.queryForObject("INSERT INTO producto (nombre, precio) VALUES ('Camiseta Azul', 21450.10) RETURNING id", Long.class);
        jdbc.update("INSERT INTO existencia (producto_id, unidades) VALUES (?, 3)", azul);
    }

    @AfterEach
    void limpiar() {
        jdbc.update("DELETE FROM pago");
        jdbc.update("DELETE FROM linea_pedido");
        jdbc.update("DELETE FROM pedido");
        jdbc.update("DELETE FROM usuario WHERE usuario IN ('ana', 'carla', 'beto')");
    }

    // Ana confirma 2 camisetas en línea: quedan 1 disponible y 2 apartadas
    long pedido() throws Exception {
        String cuerpo = mvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productos\":[{\"productoId\":" + azul + ",\"cantidad\":2}]}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(cuerpo, "$.id")).longValue();
    }

    ResultActions cancelar(long id, String motivo) throws Exception {
        String cuerpo = motivo == null ? "{}" : "{\"motivo\":\"" + motivo + "\"}";
        return mvc.perform(post("/api/pedidos/" + id + "/cancelacion").with(user("beto").roles("operador"))
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    ResultActions pagar(long id, String tarjeta, String clave) throws Exception {
        var pedido = post("/api/pedidos/" + id + "/pago").contentType(MediaType.APPLICATION_JSON)
                .content("{\"tarjeta\":\"" + tarjeta + "\"}");
        if (clave != null) pedido.header("Idempotency-Key", clave);
        return mvc.perform(pedido);
    }

    static String clave() {
        return UUID.randomUUID().toString();
    }

    int unidades() {
        return jdbc.queryForObject("SELECT unidades FROM existencia WHERE producto_id = ?", Integer.class, azul);
    }

    String estado(long id) {
        return jdbc.queryForObject("SELECT estado FROM pedido WHERE id = ?", String.class, id);
    }

    // ---- Cancelar (HU-07) ----

    // CA-1: 2 apartadas y 1 disponible; se cancela con motivo y quedan 3
    @Test
    void cancelarGuardaElMotivoYLiberaLasUnidades() throws Exception {
        long id = pedido();
        assertThat(unidades()).isEqualTo(1);
        cancelar(id, "respuesta tardía").andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("cancelado"))
                .andExpect(jsonPath("$.motivoCancelacion").value("respuesta tardía"));
        assertThat(unidades()).isEqualTo(3);
    }

    // CA-2: sin motivo no cambia nada
    @Test
    void sinMotivoNoSeCancela() throws Exception {
        long id = pedido();
        cancelar(id, null).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errores.motivo").value("Indica el motivo"));
        cancelar(id, "   ").andExpect(status().isBadRequest()).andExpect(jsonPath("$.errores.motivo").value("Indica el motivo"));
        assertThat(estado(id)).isEqualTo("pendiente_pago");
        assertThat(unidades()).isEqualTo(1);
    }

    // CA-3 y RF-12: la segunda vez avisa y no libera otra vez. En el borrador, las unidades subían a 5
    @Test
    void cancelarDosVecesLiberaUnaSola() throws Exception {
        long id = pedido();
        cancelar(id, "respuesta tardía").andExpect(status().isOk());
        cancelar(id, "respuesta tardía").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("El pedido ya está cancelado"));
        assertThat(unidades()).isEqualTo(3);
    }

    // P12 (dueña): un pedido pagado no se cancela en NexoShop; las unidades ya se vendieron
    @Test
    void unPedidoPagadoNoSeCancela() throws Exception {
        long id = pedido();
        pagar(id, APRUEBA, clave()).andExpect(status().isOk());
        cancelar(id, "se arrepintió").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Un pedido pagado no se cancela"));
        assertThat(estado(id)).isEqualTo("pagado");
        assertThat(unidades()).isEqualTo(1);
    }

    // V9: la base tampoco acepta un cancelado sin motivo. Con la regla de V4, NULL pasaba
    @Test
    void laBaseNoAceptaUnCanceladoSinMotivo() throws Exception {
        long id = pedido();
        for (String motivo : new String[] {null, "  "})
            assertThatThrownBy(() ->
                    jdbc.update("UPDATE pedido SET estado = 'cancelado', motivo_cancelacion = ? WHERE id = ?", motivo, id))
                    .hasMessageContaining("pedido_cancelado_con_motivo");
    }

    @Test
    void cancelarUnPedidoQueNoExiste() throws Exception {
        cancelar(999999, "respuesta tardía").andExpect(status().isNotFound());
    }

    // ---- Pagar (HU-04) ----

    @Test
    void elPagoAprobadoDejaElPedidoPagado() throws Exception {
        long id = pedido();
        int antes = pasarela.cobros();
        pagar(id, APRUEBA, clave()).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("pagado"));
        assertThat(pasarela.cobros()).isEqualTo(antes + 1);
        assertThat(jdbc.queryForObject("SELECT monto FROM pago WHERE pedido_id = ?", String.class, id)).isEqualTo("42900.20");
        assertThat(unidades()).isEqualTo(1);
    }

    // Doble clic: la misma clave dos veces cobra una vez y responde lo mismo
    @Test
    void laMismaClaveNoCobraDosVeces() throws Exception {
        long id = pedido();
        String clave = clave();
        int antes = pasarela.cobros();
        pagar(id, APRUEBA, clave).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("pagado"));
        pagar(id, APRUEBA, clave).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("pagado"));
        assertThat(pasarela.cobros()).isEqualTo(antes + 1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM pago WHERE pedido_id = ?", Integer.class, id)).isEqualTo(1);
    }

    // Otra clave sobre un pedido ya pagado: no cobra
    @Test
    void otroIntentoSobreUnPedidoPagadoNoCobra() throws Exception {
        long id = pedido();
        pagar(id, APRUEBA, clave()).andExpect(status().isOk());
        int antes = pasarela.cobros();
        pagar(id, APRUEBA, clave()).andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value("El pedido ya está pagado"));
        assertThat(pasarela.cobros()).isEqualTo(antes);
    }

    // P5 (dueña): rechazado, el pedido sigue pendiente y las unidades apartadas; se puede intentar con otra tarjeta
    @Test
    void unPagoRechazadoDejaElPedidoPendiente() throws Exception {
        long id = pedido();
        String clave = clave();
        pagar(id, RECHAZA, clave).andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.title").value("El pago fue rechazado"));
        assertThat(estado(id)).isEqualTo("pendiente_pago");
        assertThat(unidades()).isEqualTo(1);
        pagar(id, APRUEBA, clave).andExpect(status().isPaymentRequired());   // la misma clave: la misma respuesta
        pagar(id, APRUEBA, clave()).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("pagado"));
        assertThat(jdbc.queryForList("SELECT resultado FROM pago WHERE pedido_id = ? ORDER BY id", String.class, id))
                .containsExactly("rechazado", "aprobado");
    }

    // Cancelado (por la vendedora o porque venció): sus unidades ya se liberaron, no se cobra
    @Test
    void unPedidoCanceladoNoSePaga() throws Exception {
        long id = pedido();
        cancelar(id, "respuesta tardía").andExpect(status().isOk());
        int antes = pasarela.cobros();
        pagar(id, APRUEBA, clave()).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("El pedido está cancelado: sus unidades ya se liberaron"));
        assertThat(pasarela.cobros()).isEqualTo(antes);
        assertThat(estado(id)).isEqualTo("cancelado");
    }

    // Datos propios: Carla no paga ni descubre el pedido de Ana
    @Test
    void nadiePagaElPedidoDeOtro() throws Exception {
        long id = pedido();
        int antes = pasarela.cobros();
        mvc.perform(post("/api/pedidos/" + id + "/pago").with(user("carla").roles("cliente")).header("Idempotency-Key", clave())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"tarjeta\":\"" + APRUEBA + "\"}"))
                .andExpect(status().isNotFound());
        assertThat(pasarela.cobros()).isEqualTo(antes);
        assertThat(estado(id)).isEqualTo("pendiente_pago");
    }

    // El resultado lo decide la tarjeta de prueba, no el cuerpo
    @Test
    void elClienteNoDecideElResultado() throws Exception {
        long id = pedido();
        mvc.perform(post("/api/pedidos/" + id + "/pago").header("Idempotency-Key", clave()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"tarjeta\":\"" + RECHAZA + "\",\"aprobado\":true,\"estado\":\"pagado\"}"))
                .andExpect(status().isPaymentRequired());
        pagar(id, "5555 5555 5555 4444", clave()).andExpect(status().isBadRequest());
        assertThat(estado(id)).isEqualTo("pendiente_pago");
    }

    @Test
    void sinClaveNoSeCobra() throws Exception {
        long id = pedido();
        int antes = pasarela.cobros();
        pagar(id, APRUEBA, null).andExpect(status().isBadRequest());
        pagar(id, APRUEBA, "corta").andExpect(status().isBadRequest());
        assertThat(pasarela.cobros()).isEqualTo(antes);
    }

    // Una clave es de un solo pedido
    @Test
    void unaClaveNoSirveParaOtroPedido() throws Exception {
        jdbc.update("UPDATE existencia SET unidades = 4 WHERE producto_id = ?", azul);
        long uno = pedido();
        long otro = pedido();
        String clave = clave();
        pagar(uno, APRUEBA, clave).andExpect(status().isOk());
        pagar(otro, APRUEBA, clave).andExpect(status().isConflict());
        assertThat(estado(otro)).isEqualTo("pendiente_pago");
    }

    // Como la contraseña (lección 34): el número completo no llega al registro
    @Test
    void elNumeroDeTarjetaNoQuedaEnElRegistro(CapturedOutput salida) throws Exception {
        pagar(pedido(), APRUEBA, clave()).andExpect(status().isOk());
        assertThat(salida.getOut()).contains("tarjeta terminada en 4242").doesNotContain("4242424242424242")
                .doesNotContain(APRUEBA);
        assertThat(jdbc.queryForList("SELECT column_name FROM information_schema.columns WHERE table_name = 'pago'", String.class))
                .containsExactlyInAnyOrder("id", "pedido_id", "clave", "resultado", "monto", "creado_en");
    }
}

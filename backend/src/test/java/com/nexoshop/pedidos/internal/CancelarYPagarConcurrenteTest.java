package com.nexoshop.pedidos.internal;

import static org.assertj.core.api.Assertions.assertThat;

import com.nexoshop.TestcontainersConfiguration;
import com.nexoshop.pagos.internal.PasarelaSimulada;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

// Lección 38 · RF-12 y RNF-05: cancelar, pagar y vencer llegan a la vez sobre el mismo pedido. Gana uno solo,
// y las unidades se liberan una vez o ninguna. También P4: el vencimiento de los pedidos en línea.
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CancelarYPagarConcurrenteTest {

    static final String APRUEBA = "4242 4242 4242 4242";

    @Autowired
    PedidoServicio servicio;

    @Autowired
    PasarelaSimulada pasarela;

    @Autowired
    JdbcTemplate jdbc;

    long azul;

    @BeforeEach
    void datos() {
        limpiar();
        jdbc.update("DELETE FROM existencia");
        jdbc.update("DELETE FROM producto");
        jdbc.update("INSERT INTO usuario (usuario, hash_contrasena, rol) VALUES ('ana', '{noop}x', 'cliente')");
        azul = jdbc.queryForObject("INSERT INTO producto (nombre, precio) VALUES ('Camiseta Azul', 21450.10) RETURNING id", Long.class);
        jdbc.update("INSERT INTO existencia (producto_id, unidades) VALUES (?, 100000)", azul);
    }

    @AfterEach
    void limpiar() {
        jdbc.update("DELETE FROM pago");
        jdbc.update("DELETE FROM linea_pedido");
        jdbc.update("DELETE FROM pedido");
        jdbc.update("DELETE FROM usuario WHERE usuario = 'ana'");
    }

    long pedido(Canal canal) {
        return servicio.confirmar(canal, "ana", new PedidoSolicitud(List.of(new PedidoSolicitud.Linea(azul, 2)))).id();
    }

    int unidades() {
        return jdbc.queryForObject("SELECT unidades FROM existencia WHERE producto_id = ?", Integer.class, azul);
    }

    String estado(long id) {
        return jdbc.queryForObject("SELECT estado FROM pedido WHERE id = ?", String.class, id);
    }

    // Lo que no es un 409 esperado (un deadlock, un 500) se cuenta por tipo y, al final, debe ser cero
    final Map<String, Integer> errores = new ConcurrentHashMap<>();

    // Lanza todas las tareas a la vez, espera a todas y cuenta las que terminaron bien
    int aLaVez(ExecutorService hilos, List<Callable<Object>> tareas) throws Exception {
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<Boolean>> resultados = new ArrayList<>();
        for (var t : tareas) resultados.add(hilos.submit(() -> {
            salida.await();
            try {
                t.call();
                return true;
            } catch (ResponseStatusException conflicto) {
                if (conflicto.getStatusCode().value() != 409) errores.merge("HTTP " + conflicto.getStatusCode(), 1, Integer::sum);
                return false;
            } catch (RuntimeException otro) {
                errores.merge(otro.getClass().getSimpleName(), 1, Integer::sum);
                return false;
            }
        }));
        salida.countDown();
        int bien = 0;
        for (var r : resultados) if (r.get()) bien++;
        return bien;
    }

    // RF-12: 20 cancelaciones del mismo pedido a la vez (doble clic de la vendedora, dos pestañas): una cancela, 19 reciben 409
    @Test
    void veinteCancelacionesALaVezLiberanUnaSolaVez() throws Exception {
        ExecutorService hilos = Executors.newFixedThreadPool(20);
        int liberadasDeMas = 0;
        try {
            for (int r = 0; r < 50; r++) {
                long id = pedido(Canal.WEB);
                int antes = unidades();
                var tareas = new ArrayList<Callable<Object>>();
                for (int i = 0; i < 20; i++) tareas.add(() -> servicio.cancelar(id, "respuesta tardía"));
                int pasaron = aLaVez(hilos, tareas);
                int liberadas = unidades() - antes;
                liberadasDeMas += liberadas - 2;
                assertThat(pasaron).as("repetición %d · cancelaciones que pasaron · unidades liberadas: %d de 2", r, liberadas)
                        .isEqualTo(1);
            }
        } finally {
            hilos.shutdown();
        }
        System.out.printf("Cancelar 20 veces a la vez · unidades liberadas de más: %d · errores: %s%n", liberadasDeMas, errores);
        assertThat(errores).as("errores inesperados").isEmpty();
        assertThat(liberadasDeMas).isZero();
    }

    // El cliente paga justo cuando la vendedora cancela y vence el tiempo: pagado o cancelado, nunca los dos
    @Test
    void pagarCancelarYVencerALaVezDejanUnSoloFinal() throws Exception {
        ExecutorService hilos = Executors.newFixedThreadPool(3);
        int pagados = 0;
        int cancelados = 0;
        try {
            for (int r = 0; r < 50; r++) {
                long id = pedido(Canal.WEB);
                jdbc.update("UPDATE pedido SET creado_en = now() - interval '31 minutes' WHERE id = ?", id);
                int antes = unidades();
                int cobrosAntes = pasarela.cobros();
                aLaVez(hilos, List.of(
                        () -> servicio.pagar(id, "ana", APRUEBA, UUID.randomUUID().toString()),
                        () -> servicio.cancelar(id, "respuesta tardía"),
                        () -> servicio.vencerApartados()));
                String fin = estado(id);
                int cobros = pasarela.cobros() - cobrosAntes;
                if (fin.equals("pagado")) {
                    pagados++;
                    assertThat(unidades()).as("pagado: sus unidades siguen fuera").isEqualTo(antes);
                    assertThat(cobros).isEqualTo(1);
                } else {
                    cancelados++;
                    assertThat(fin).isEqualTo("cancelado");
                    assertThat(unidades()).as("cancelado: se liberan una vez").isEqualTo(antes + 2);
                    assertThat(cobros).as("cancelado antes de cobrar").isZero();
                }
            }
        } finally {
            hilos.shutdown();
        }
        System.out.printf("Pagar, cancelar y vencer a la vez · pagados: %d · cancelados: %d · errores: %s%n", pagados, cancelados, errores);
        assertThat(errores).as("errores inesperados").isEmpty();
    }

    // Dos intentos con claves distintas a la vez (dos pestañas): un cobro
    @Test
    void dosPagosALaVezCobranUnaVez() throws Exception {
        ExecutorService hilos = Executors.newFixedThreadPool(2);
        try {
            for (int r = 0; r < 30; r++) {
                long id = pedido(Canal.WEB);
                int antes = pasarela.cobros();
                int bien = aLaVez(hilos, List.of(
                        () -> servicio.pagar(id, "ana", APRUEBA, UUID.randomUUID().toString()),
                        () -> servicio.pagar(id, "ana", APRUEBA, UUID.randomUUID().toString())));
                assertThat(bien).isEqualTo(1);
                assertThat(pasarela.cobros() - antes).as("cobros, repetición %d", r).isEqualTo(1);
            }
        } finally {
            hilos.shutdown();
        }
        assertThat(errores).as("errores inesperados").isEmpty();
    }

    // P4 (vendedora): en línea, 30 minutos. WhatsApp no vence solo (P14). Lo pagado no se toca
    @Test
    void venceSoloLoPendienteEnLineaDespuesDeTreintaMinutos() {
        long viejo = pedido(Canal.WEB);
        long reciente = pedido(Canal.WEB);
        long whatsapp = pedido(Canal.WHATSAPP);
        long pagado = pedido(Canal.WEB);
        servicio.pagar(pagado, "ana", APRUEBA, UUID.randomUUID().toString());
        jdbc.update("UPDATE pedido SET creado_en = now() - interval '31 minutes' WHERE id IN (?, ?, ?)", viejo, whatsapp, pagado);
        jdbc.update("UPDATE pedido SET creado_en = now() - interval '29 minutes' WHERE id = ?", reciente);
        int antes = unidades();

        assertThat(servicio.vencerApartados()).isEqualTo(1);

        assertThat(estado(viejo)).isEqualTo("cancelado");
        assertThat(jdbc.queryForObject("SELECT motivo_cancelacion FROM pedido WHERE id = ?", String.class, viejo))
                .isEqualTo("Venció el tiempo de apartado (30 min)");
        assertThat(estado(reciente)).isEqualTo("pendiente_pago");
        assertThat(estado(whatsapp)).isEqualTo("pendiente_pago");
        assertThat(estado(pagado)).isEqualTo("pagado");
        assertThat(unidades()).isEqualTo(antes + 2);
        assertThat(servicio.vencerApartados()).as("la segunda revisión no libera otra vez").isZero();
    }
}

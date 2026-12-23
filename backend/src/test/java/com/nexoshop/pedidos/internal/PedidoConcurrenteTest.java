package com.nexoshop.pedidos.internal;

import static org.assertj.core.api.Assertions.assertThat;

import com.nexoshop.TestcontainersConfiguration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Callable;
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

// RNF-05 y HU-03 CA-3, ahora con pedidos completos: transacción, líneas y tres canales a la vez
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class PedidoConcurrenteTest {

    @Autowired
    PedidoServicio servicio;

    @Autowired
    JdbcTemplate jdbc;

    long a;
    long b;

    @BeforeEach
    void datos() {
        limpiar();
        jdbc.update("DELETE FROM existencia");
        jdbc.update("DELETE FROM producto");
        jdbc.update("INSERT INTO usuario (usuario, hash_contrasena, rol) VALUES ('ana', '{noop}x', 'cliente')");
        a = producto("Camiseta Azul");
        b = producto("Camiseta Verde");
    }

    @AfterEach
    void limpiar() {
        jdbc.update("DELETE FROM pago");
        jdbc.update("DELETE FROM linea_pedido");
        jdbc.update("DELETE FROM pedido");
        jdbc.update("DELETE FROM usuario WHERE usuario = 'ana'");
    }

    long producto(String nombre) {
        long id = jdbc.queryForObject("INSERT INTO producto (nombre, precio) VALUES (?, 21450.10) RETURNING id", Long.class, nombre);
        jdbc.update("INSERT INTO existencia (producto_id, unidades) VALUES (?, 0)", id);
        return id;
    }

    static PedidoSolicitud pedido(long... ids) {
        var lineas = new ArrayList<PedidoSolicitud.Linea>();
        for (long id : ids) lineas.add(new PedidoSolicitud.Linea(id, 1));
        return new PedidoSolicitud(lineas);
    }

    // Errores que no son "no alcanzó" (un 500): se cuentan por tipo y, al final, deben ser cero
    final Map<String, Integer> errores = new ConcurrentHashMap<>();

    // Lanza todas las tareas a la vez, espera a todas y cuenta las que confirmaron
    int aLaVez(ExecutorService hilos, List<Callable<Object>> tareas) throws Exception {
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<Boolean>> resultados = new ArrayList<>();
        for (var t : tareas) resultados.add(hilos.submit(() -> {
            salida.await();
            try {
                t.call();
                return true;
            } catch (PedidoPorRevisar noAlcanzo) {
                return false;
            } catch (RuntimeException otro) {
                errores.merge(otro.getClass().getSimpleName(), 1, Integer::sum);
                return false;
            }
        }));
        salida.countDown();
        int confirmados = 0;
        for (var r : resultados) if (r.get()) confirmados++;
        return confirmados;
    }

    // Queda 1 unidad y llegan 20 confirmaciones por los tres canales: exactamente 1, 100 de 100 veces
    @Test
    void laUltimaUnidadEsDeUnSoloPedido() throws Exception {
        ExecutorService hilos = Executors.newFixedThreadPool(20);
        try {
            for (int r = 0; r < 100; r++) {
                jdbc.update("UPDATE existencia SET unidades = 1 WHERE producto_id = ?", a);
                var tareas = new ArrayList<Callable<Object>>();
                for (int i = 0; i < 20; i++) {
                    Canal canal = Canal.values()[i % 3];
                    tareas.add(() -> servicio.confirmar(canal, "ana", pedido(a)));
                }
                int antes = jdbc.queryForObject("SELECT count(*) FROM pedido", Integer.class);
                assertThat(aLaVez(hilos, tareas)).as("repetición %d", r).isEqualTo(1);
                assertThat(errores).as("errores inesperados").isEmpty();
                assertThat(jdbc.queryForObject("SELECT unidades FROM existencia WHERE producto_id = ?", Integer.class, a)).isZero();
                assertThat(jdbc.queryForObject("SELECT count(*) FROM pedido", Integer.class)).isEqualTo(antes + 1);
            }
        } finally {
            hilos.shutdown();
        }
    }

    // Dos productos, pedidos con el orden al revés (A, B) y (B, A): sin orden fijo, se bloquean el uno al otro
    @Test
    void elOrdenDelCarritoNoBloqueaAOtrosPedidos() throws Exception {
        jdbc.update("UPDATE existencia SET unidades = 10000");
        ExecutorService hilos = Executors.newFixedThreadPool(20);
        int confirmados = 0;
        try {
            for (int r = 0; r < 30; r++) {
                var tareas = new ArrayList<Callable<Object>>();
                for (int i = 0; i < 20; i++) {
                    var p = i % 2 == 0 ? pedido(a, b) : pedido(b, a);
                    tareas.add(() -> servicio.confirmar(Canal.WEB, "ana", p));
                }
                confirmados += aLaVez(hilos, tareas);
            }
        } finally {
            hilos.shutdown();
        }
        System.out.printf("Pedidos con el orden al revés · confirmados: %d de 600 · errores: %s%n", confirmados, errores);
        assertThat(errores).as("errores inesperados").isEmpty();
        assertThat(confirmados).isEqualTo(600);
        assertThat(jdbc.queryForObject("SELECT sum(unidades) FROM existencia", Integer.class)).isEqualTo(20000 - 1200);
    }
}

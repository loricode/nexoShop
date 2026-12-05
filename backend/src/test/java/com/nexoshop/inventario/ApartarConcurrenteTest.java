package com.nexoshop.inventario;

import static org.assertj.core.api.Assertions.assertThat;

import com.nexoshop.TestcontainersConfiguration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

// RNF-05: queda 1 unidad y llegan 20 confirmaciones a la vez → exactamente 1 apartada y 0 unidades, 100 de 100 veces
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ApartarConcurrenteTest {

    @Autowired
    Inventario inventario;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void laUltimaUnidadSeApartaUnaSolaVez() throws Exception {
        jdbc.update("DELETE FROM existencia");
        jdbc.update("DELETE FROM producto");
        long id = jdbc.queryForObject("INSERT INTO producto (nombre) VALUES ('Camiseta Azul') RETURNING id", Long.class);
        jdbc.update("INSERT INTO existencia (producto_id, unidades) VALUES (?, 0)", id);

        int fallan = 0;
        int peor = 0;
        int quedanEnElPeor = 0;
        ExecutorService hilos = Executors.newFixedThreadPool(20);
        try {
            for (int r = 0; r < 100; r++) {
                jdbc.update("UPDATE existencia SET unidades = 1 WHERE producto_id = ?", id);
                CountDownLatch salida = new CountDownLatch(1);
                List<Future<Boolean>> confirmaciones = new ArrayList<>();
                for (int i = 0; i < 20; i++) {
                    confirmaciones.add(hilos.submit(() -> {
                        salida.await();
                        return inventario.apartar(id, 1);
                    }));
                }
                salida.countDown(); // las 20 salen a la vez
                int apartadas = 0;
                for (Future<Boolean> c : confirmaciones) {
                    if (c.get()) apartadas++;
                }
                int quedan = jdbc.queryForObject("SELECT unidades FROM existencia WHERE producto_id = ?", Integer.class, id);
                if (apartadas != 1 || quedan != 0) fallan++;
                if (apartadas > peor) {
                    peor = apartadas;
                    quedanEnElPeor = quedan;
                }
            }
        } finally {
            hilos.shutdown();
        }
        System.out.printf("RNF-05 · repeticiones que fallan: %d de 100 · peor caso: %d apartadas de 1 unidad, quedan %d%n",
                fallan, peor, quedanEnElPeor);
        assertThat(fallan).isZero();
    }
}

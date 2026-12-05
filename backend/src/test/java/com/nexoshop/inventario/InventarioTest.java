package com.nexoshop.inventario;

import static org.assertj.core.api.Assertions.assertThat;

import com.nexoshop.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

// La ventanilla del inventario, con PostgreSQL real
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class InventarioTest {

    @Autowired
    Inventario inventario;

    @Autowired
    JdbcTemplate jdbc;

    long id;

    @BeforeEach
    void datos() {
        jdbc.update("DELETE FROM existencia");
        jdbc.update("DELETE FROM producto");
        id = jdbc.queryForObject("INSERT INTO producto (nombre) VALUES ('Camiseta Azul') RETURNING id", Long.class);
        jdbc.update("INSERT INTO existencia (producto_id, unidades) VALUES (?, 3)", id);
    }

    int unidades() {
        return jdbc.queryForObject("SELECT unidades FROM existencia WHERE producto_id = ?", Integer.class, id);
    }

    @Test
    void apartarDescuentaSiAlcanzan() {
        assertThat(inventario.apartar(id, 2)).isTrue();
        assertThat(unidades()).isEqualTo(1);
    }

    // RF-07: si no alcanzan, se rechaza y las unidades no cambian
    @Test
    void apartarRechazaSiNoAlcanzan() {
        assertThat(inventario.apartar(id, 4)).isFalse();
        assertThat(unidades()).isEqualTo(3);
    }

    // RF-11
    @Test
    void liberarDevuelveLasUnidades() {
        inventario.apartar(id, 2);
        inventario.liberar(id, 2);
        assertThat(unidades()).isEqualTo(3);
    }
}

package com.nexoshop.catalogo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nexoshop.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

// Tarea 2.1 (D4, D5): Flyway aplica V1 en una base vacía
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class MigracionTest {

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void flywayCreaLaTablaYLaExtension() {
        assertThat(jdbc.queryForObject("SELECT count(*) FROM pg_extension WHERE extname = 'unaccent'", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM producto", Integer.class)).isZero();
    }

    @Test
    void existenciasNegativasSeRechazan() {
        assertThatThrownBy(() -> jdbc.update("INSERT INTO producto (nombre, existencias) VALUES ('Camiseta Azul', -1)"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}

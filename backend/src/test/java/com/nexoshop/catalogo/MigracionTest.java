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

// Flyway aplica V1 y V2 en una base vacía
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class MigracionTest {

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void flywayCreaLasTablasYLaExtension() {
        assertThat(jdbc.queryForObject("SELECT count(*) FROM pg_extension WHERE extname = 'unaccent'", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM existencia", Integer.class)).isZero();
        // V2: la columna existencias ya no está en producto
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM information_schema.columns WHERE table_name = 'producto' AND column_name = 'existencias'",
                Integer.class)).isZero();
    }

    @Test
    void unidadesNegativasSeRechazan() {
        Long id = jdbc.queryForObject("INSERT INTO producto (nombre) VALUES ('Camiseta Azul') RETURNING id", Long.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO existencia (producto_id, unidades) VALUES (?, -1)", id))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}

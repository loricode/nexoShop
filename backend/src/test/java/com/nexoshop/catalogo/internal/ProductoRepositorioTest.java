package com.nexoshop.catalogo.internal;

import static org.assertj.core.api.Assertions.assertThat;
import com.nexoshop.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

// Tareas 3.1 y 3.2 (D5): búsqueda por nombre en PostgreSQL real
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class ProductoRepositorioTest {

    @Autowired
    ProductoRepositorio repositorio;

    // Escenario "Encontrar un producto por su nombre"
    @Test
    void encontrarUnProductoPorSuNombre() {
        repositorio.save(new Producto("camiseta azul", 3));
        assertThat(repositorio.buscarPorNombre("camiseta azul")).extracting(Producto::getNombre).containsExactly("camiseta azul");
    }

    // Escenario "Buscar sin distinguir mayúsculas"
    @Test
    void buscarSinDistinguirMayusculas() {
        repositorio.save(new Producto("Camiseta Azul", 3));
        assertThat(repositorio.buscarPorNombre("camiseta azul")).extracting(Producto::getNombre).containsExactly("Camiseta Azul");
    }

    // Escenario "Buscar sin tildes"
    @Test
    void buscarSinTildes() {
        repositorio.save(new Producto("Café de Nariño", 5));
        assertThat(repositorio.buscarPorNombre("cafe")).extracting(Producto::getNombre).containsExactly("Café de Nariño");
    }

    // Escenario "Ningún producto coincide" (la parte del repositorio: lista vacía)
    @Test
    void ningunProductoCoincide() {
        repositorio.save(new Producto("Camiseta Azul", 3));
        assertThat(repositorio.buscarPorNombre("xyz")).isEmpty();
    }

    // Tarea 3.2: el texto va como parámetro
    @Test
    void elTextoVaComoParametro() {
        repositorio.save(new Producto("Camiseta Azul", 3));
        assertThat(repositorio.buscarPorNombre("' OR 1=1 --")).isEmpty();
    }
}

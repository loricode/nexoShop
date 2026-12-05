package com.nexoshop;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

// Cada paquete directo de com.nexoshop es un módulo (catalogo, pedidos…).
// Su paquete raíz es la puerta (API pública); sus subpaquetes, como internal, son privados.
class ModularidadTest {

    ApplicationModules modulos = ApplicationModules.of(NexoshopApplication.class);

    @Test
    void mostrarLosModulos() {
        modulos.forEach(System.out::println);
    }

    // Falla si un módulo usa lo interno de otro o si hay ciclos entre módulos
    @Test
    void respetarLasFronteras() {
        modulos.verify();
    }

    // Escribe el diagrama de módulos y dependencias en target/spring-modulith-docs/
    @Test
    void escribirElDiagrama() {
        new Documenter(modulos).writeModulesAsPlantUml();
    }
}

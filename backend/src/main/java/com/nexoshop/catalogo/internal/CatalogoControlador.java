package com.nexoshop.catalogo.internal;

import com.nexoshop.catalogo.CatalogoServicio;
import com.nexoshop.catalogo.ProductoEncontrado;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// D2: consulta pública (RF-18). Sin coincidencias responde 200 con [].
@Tag(name = "Productos")
@RestController
@RequestMapping("/api/catalogo/productos")
class CatalogoControlador {

    private final CatalogoServicio servicio;

    CatalogoControlador(CatalogoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping(params = "nombre")
    List<ProductoEncontrado> buscar(
            // params = "nombre" ya exige que venga; required = false es para la carta, que comparte la ruta con listar
            @Parameter(description = "Búsqueda sin mayúsculas ni tildes (lección 22)", example = "cafe")
            @RequestParam(required = false) String nombre) {
        return servicio.buscar(nombre);
    }
}

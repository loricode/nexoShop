package com.nexoshop.catalogo.internal;

import com.nexoshop.catalogo.CatalogoServicio;
import com.nexoshop.catalogo.ProductoEncontrado;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// D2: consulta pública (RF-18). Sin coincidencias responde 200 con [].
@RestController
@RequestMapping("/api/catalogo/productos")
class CatalogoControlador {

    private final CatalogoServicio servicio;

    CatalogoControlador(CatalogoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping(params = "nombre")
    List<ProductoEncontrado> buscar(@RequestParam String nombre) {
        return servicio.buscar(nombre);
    }
}

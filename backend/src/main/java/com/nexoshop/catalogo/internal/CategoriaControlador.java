package com.nexoshop.catalogo.internal;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

// El mesero: recibe el pedido HTTP, lo pasa a la cocina y devuelve el código correcto. No toca la despensa.
@RestController
@RequestMapping("/api/catalogo/categorias")
class CategoriaControlador {

    private final CategoriaServicio servicio;

    CategoriaControlador(CategoriaServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    List<CategoriaRespuesta> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    ResponseEntity<CategoriaRespuesta> obtener(@PathVariable long id) {
        return ResponseEntity.of(servicio.obtener(id));                      // 200 o 404
    }

    @PostMapping
    ResponseEntity<CategoriaRespuesta> crear(@RequestBody CategoriaSolicitud solicitud) {
        var creada = servicio.crear(solicitud);
        var ubicacion = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(creada.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creada);               // 201 + Location
    }

    @PutMapping("/{id}")
    ResponseEntity<CategoriaRespuesta> renombrar(@PathVariable long id, @RequestBody CategoriaSolicitud solicitud) {
        return ResponseEntity.of(servicio.renombrar(id, solicitud));         // 200 o 404
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> eliminar(@PathVariable long id) {
        return servicio.eliminar(id) ? ResponseEntity.noContent().build()    // 204
                                     : ResponseEntity.notFound().build();    // 404
    }
}

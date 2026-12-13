package com.nexoshop.catalogo.internal;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

// El mesero de los productos. La búsqueda por nombre (?nombre=) sigue en CatalogoControlador: el frontend la usa.
@RestController
@RequestMapping("/api/catalogo/productos")
class ProductoControlador {

    private final ProductoServicio servicio;

    ProductoControlador(ProductoServicio servicio) {
        this.servicio = servicio;
    }

    // ?page=0&size=20&sort=nombre · RF-19: ?categoria=1
    @GetMapping(params = "!nombre")
    Pagina<ProductoRespuesta> listar(@RequestParam(required = false) Long categoria,
                                     @PageableDefault(size = 20, sort = "nombre") Pageable pagina) {
        return servicio.listar(categoria, pagina);
    }

    @GetMapping("/{id}")
    ResponseEntity<ProductoRespuesta> obtener(@PathVariable long id) {
        return ResponseEntity.of(servicio.obtener(id));                      // 200 o 404
    }

    @PostMapping
    ResponseEntity<ProductoRespuesta> crear(@RequestBody ProductoSolicitud solicitud) {
        var creado = servicio.crear(solicitud);
        var ubicacion = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);               // 201 + Location
    }

    @PutMapping("/{id}")
    ResponseEntity<ProductoRespuesta> reemplazar(@PathVariable long id, @RequestBody ProductoSolicitud solicitud) {
        return ResponseEntity.of(servicio.reemplazar(id, solicitud));        // 200 o 404
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> eliminar(@PathVariable long id) {
        return servicio.eliminar(id) ? ResponseEntity.noContent().build()    // 204
                                     : ResponseEntity.notFound().build();    // 404
    }
}

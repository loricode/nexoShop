package com.nexoshop.catalogo.internal;

import com.nexoshop.catalogo.internal.RespuestasDeError.Responde400;
import com.nexoshop.catalogo.internal.RespuestasDeError.Responde404;
import com.nexoshop.catalogo.internal.RespuestasDeError.Responde409;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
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
@Tag(name = "Productos", description = "Catálogo de NexoShop (RF-19)")
@RestController
@RequestMapping("/api/catalogo/productos")
class ProductoControlador {

    private final ProductoServicio servicio;

    ProductoControlador(ProductoServicio servicio) {
        this.servicio = servicio;
    }

    // OpenAPI admite una sola operación por ruta y verbo: esta y la búsqueda (?nombre=) se documentan juntas
    @Operation(summary = "Listar por páginas o buscar por nombre",
            description = "Sin ?nombre=: una página (20 por defecto, máximo 100) y ?categoria= filtra (RF-19). "
                    + "Con ?nombre=: la búsqueda de la lección 22, una lista sin páginas")
    @GetMapping(params = "!nombre")
    Pagina<ProductoRespuesta> listar(@RequestParam(required = false) Long categoria,
                                     @ParameterObject @PageableDefault(size = 20, sort = "nombre") Pageable pagina) {
        return servicio.listar(categoria, pagina);
    }

    @Operation(summary = "Obtener un producto")
    @ApiResponse(responseCode = "200", description = "El producto")   // con un @ApiResponse, springdoc ya no pone el 200
    @Responde404
    @GetMapping("/{id}")
    ProductoRespuesta obtener(@PathVariable long id) {
        return servicio.obtener(id).orElseThrow(() -> new NoEncontrado("El producto", id));     // 404
    }

    @Operation(summary = "Crear un producto")
    @ApiResponse(responseCode = "201", description = "Creado; la ruta del nuevo producto va en Location")
    @Responde400
    @SecurityRequirement(name = "bearer")
    @PostMapping
    ResponseEntity<ProductoRespuesta> crear(@Valid @RequestBody ProductoSolicitud solicitud) {
        var creado = servicio.crear(solicitud);
        var ubicacion = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);               // 201 + Location
    }

    @Operation(summary = "Reemplazar nombre, precio y categoría")
    @ApiResponse(responseCode = "200", description = "El producto cambiado")
    @Responde400
    @Responde404
    @SecurityRequirement(name = "bearer")
    @PutMapping("/{id}")
    ProductoRespuesta reemplazar(@PathVariable long id, @Valid @RequestBody ProductoSolicitud solicitud) {
        return servicio.reemplazar(id, solicitud).orElseThrow(() -> new NoEncontrado("El producto", id));
    }

    @Operation(summary = "Eliminar un producto")
    @ApiResponse(responseCode = "204", description = "Eliminado")
    @Responde404
    @Responde409
    @SecurityRequirement(name = "bearer")
    @DeleteMapping("/{id}")
    ResponseEntity<Void> eliminar(@PathVariable long id) {
        if (!servicio.eliminar(id)) throw new NoEncontrado("El producto", id);
        return ResponseEntity.noContent().build();                           // 204
    }
}

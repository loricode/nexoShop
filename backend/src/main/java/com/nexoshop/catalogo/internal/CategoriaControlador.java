package com.nexoshop.catalogo.internal;

import com.nexoshop.catalogo.internal.RespuestasDeError.Responde400;
import com.nexoshop.catalogo.internal.RespuestasDeError.Responde404;
import com.nexoshop.catalogo.internal.RespuestasDeError.Responde409;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
@Tag(name = "Categorías", description = "RF-19: cada producto en una categoría como máximo")
@RestController
@RequestMapping("/api/catalogo/categorias")
class CategoriaControlador {

    private final CategoriaServicio servicio;

    CategoriaControlador(CategoriaServicio servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Listar todas, por nombre")
    @GetMapping
    List<CategoriaRespuesta> listar() {
        return servicio.listar();
    }

    @Operation(summary = "Obtener una categoría")
    @ApiResponse(responseCode = "200", description = "La categoría")
    @Responde404
    @GetMapping("/{id}")
    CategoriaRespuesta obtener(@PathVariable long id) {
        return servicio.obtener(id).orElseThrow(() -> new NoEncontrado("La categoría", id));    // 404
    }

    @Operation(summary = "Crear una categoría")
    @ApiResponse(responseCode = "201", description = "Creada; la ruta de la nueva categoría va en Location")
    @Responde400
    @Responde409
    @SecurityRequirement(name = "bearer")
    @PostMapping
    ResponseEntity<CategoriaRespuesta> crear(@Valid @RequestBody CategoriaSolicitud solicitud) {
        var creada = servicio.crear(solicitud);
        var ubicacion = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(creada.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creada);               // 201 + Location
    }

    @Operation(summary = "Renombrar una categoría")
    @ApiResponse(responseCode = "200", description = "La categoría renombrada")
    @Responde400
    @Responde404
    @Responde409
    @SecurityRequirement(name = "bearer")
    @PutMapping("/{id}")
    CategoriaRespuesta renombrar(@PathVariable long id, @Valid @RequestBody CategoriaSolicitud solicitud) {
        return servicio.renombrar(id, solicitud).orElseThrow(() -> new NoEncontrado("La categoría", id));
    }

    @Operation(summary = "Eliminar una categoría sin productos")
    @ApiResponse(responseCode = "204", description = "Eliminada")
    @Responde404
    @Responde409
    @SecurityRequirement(name = "bearer")
    @DeleteMapping("/{id}")
    ResponseEntity<Void> eliminar(@PathVariable long id) {
        if (!servicio.eliminar(id)) throw new NoEncontrado("La categoría", id);
        return ResponseEntity.noContent().build();                           // 204
    }
}

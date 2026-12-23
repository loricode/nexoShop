package com.nexoshop.pedidos.internal;

import com.nexoshop.usuarios.ClienteUOperador;
import com.nexoshop.usuarios.SoloCliente;
import com.nexoshop.usuarios.SoloOperador;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

// Tres puertas para confirmar, una por canal: el canal lo dicen la ruta y el rol, nunca el cuerpo.
// No hay "cambiar estado": pagar y cancelar son acciones, cada una con sus reglas (lección 38).
@Tag(name = "Pedidos", description = "RF-06 a RF-12: confirmar aparta las unidades, todo o nada; pagar; cancelar con motivo")
@RestController
@RequestMapping("/api/pedidos")
class PedidoControlador {

    private final PedidoServicio servicio;

    PedidoControlador(PedidoServicio servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Confirmar un pedido en línea", description = "Queda pendiente de pago, con sus unidades apartadas")
    @Confirmar
    @SoloCliente
    @PostMapping
    ResponseEntity<PedidoRespuesta> enLinea(@Valid @RequestBody PedidoSolicitud pedido, Authentication quien) {
        return creado(servicio.confirmar(Canal.WEB, quien.getName(), pedido));
    }

    @Operation(summary = "Registrar un pedido de WhatsApp", description = "Queda pendiente de pago, con sus unidades apartadas")
    @Confirmar
    @SoloOperador
    @PostMapping("/whatsapp")
    ResponseEntity<PedidoRespuesta> porWhatsapp(@Valid @RequestBody PedidoSolicitud pedido, Authentication quien) {
        return creado(servicio.confirmar(Canal.WHATSAPP, quien.getName(), pedido));
    }

    @Operation(summary = "Registrar una venta del mostrador", description = "Se cobra en el acto: queda pagada (propuesta)")
    @Confirmar
    @SoloOperador
    @PostMapping("/mostrador")
    ResponseEntity<PedidoRespuesta> enMostrador(@Valid @RequestBody PedidoSolicitud pedido, Authentication quien) {
        return creado(servicio.confirmar(Canal.MOSTRADOR, quien.getName(), pedido));
    }

    @Operation(summary = "Ver un pedido", description = "El cliente ve solo los suyos; el operador, todos")
    @ApiResponse(responseCode = "200", description = "El pedido, con el precio de ese día en cada línea")
    @ApiResponse(responseCode = "404", description = "No existe, o es de otra persona",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ClienteUOperador
    @GetMapping("/{id}")
    PedidoRespuesta ver(@PathVariable long id, Authentication quien) {
        boolean esOperador = quien.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_operador"));
        return servicio.ver(id, quien.getName(), esOperador);
    }

    @Operation(summary = "Cancelar un pedido", description = "Con motivo. Libera sus unidades apartadas una sola vez (RF-11, RF-12)")
    @ApiResponse(responseCode = "200", description = "Cancelado: el motivo quedó guardado y las unidades, libres")
    @ApiResponse(responseCode = "400", description = "Sin motivo: \"Indica el motivo\"", content = @Content(
            mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "No existe", content = @Content(
            mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Ya estaba cancelado, o está pagado (P12)", content = @Content(
            mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @SoloOperador
    @PostMapping("/{id}/cancelacion")
    PedidoRespuesta cancelar(@PathVariable long id, @Valid @RequestBody CancelacionSolicitud cancelacion) {
        return servicio.cancelar(id, cancelacion.motivo());
    }

    @Operation(summary = "Pagar un pedido (pago simulado)", description = "La cabecera Idempotency-Key identifica el intento: "
            + "si se repite, responde lo mismo y no cobra otra vez")
    @ApiResponse(responseCode = "200", description = "Pago aprobado: el pedido queda pagado")
    @ApiResponse(responseCode = "400", description = "Sin Idempotency-Key, o la tarjeta no es de prueba", content = @Content(
            mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "402", description = "Pago rechazado: el pedido sigue pendiente (P5)", content = @Content(
            mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "No existe, o es de otra persona", content = @Content(
            mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Ya está pagado o cancelado, o la clave se usó con otro pedido",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @SoloCliente
    @PostMapping("/{id}/pago")
    PedidoRespuesta pagar(@PathVariable long id, @RequestHeader(name = "Idempotency-Key", required = false) String clave,
                          @Valid @RequestBody PagoSolicitud pago, Authentication quien) {
        if (clave == null || clave.isBlank() || clave.length() < 8 || clave.length() > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Envía la cabecera Idempotency-Key: un valor nuevo por cada intento de pago, de 8 a 100 caracteres");
        return servicio.pagar(id, quien.getName(), pago.tarjeta(), clave);
    }

    private static ResponseEntity<PedidoRespuesta> creado(PedidoRespuesta pedido) {
        return ResponseEntity.created(URI.create("/api/pedidos/" + pedido.id())).body(pedido);
    }

    // Los códigos de las tres confirmaciones
    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponse(responseCode = "201", description = "Confirmado: las unidades quedaron apartadas")
    @ApiResponse(responseCode = "400", description = "Sin productos, o una cantidad menor que 1 o con decimales",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Un producto no alcanza, no existe o no tiene precio: no se apartó nada",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @interface Confirmar {
    }
}

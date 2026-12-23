package com.nexoshop.pedidos.internal;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

// La tabla es de la lección 30 (V4). Sin setEstado: el estado solo cambia por las acciones pagar y cancelar,
// y cada una revisa los pasos de EstadoPedido. Quien las llama tiene la fila bloqueada (PedidoRepositorio.paraCambiar).
@Entity
class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private Canal canal;

    @Column(nullable = false, length = 20)
    private EstadoPedido estado;

    @Column(name = "motivo_cancelacion", length = 200)
    private String motivoCancelacion;   // RF-11, lección 38

    @Column(name = "creado_en", nullable = false)
    private Instant creadoEn;

    @Column(name = "usuario_id")
    private Long usuarioId;              // quien lo registró: el cliente o el operador

    @ElementCollection
    @CollectionTable(name = "linea_pedido", joinColumns = @JoinColumn(name = "pedido_id"))
    private List<LineaPedido> lineas = new ArrayList<>();

    protected Pedido() {
    }

    Pedido(Canal canal, Long usuarioId, List<LineaPedido> lineas) {
        this.canal = canal;
        this.estado = canal.estadoInicial;
        this.usuarioId = usuarioId;
        this.creadoEn = Instant.now();
        this.lineas.addAll(lineas);
    }

    Long getId() { return id; }
    Canal getCanal() { return canal; }
    EstadoPedido getEstado() { return estado; }
    Instant getCreadoEn() { return creadoEn; }
    Long getUsuarioId() { return usuarioId; }
    List<LineaPedido> getLineas() { return List.copyOf(lineas); }
    String getMotivoCancelacion() { return motivoCancelacion; }

    // RF-08
    void pagar() {
        pasarA(EstadoPedido.PAGADO);
    }

    // RF-11: siempre con motivo. Liberar las unidades es del servicio, una sola vez (RF-12)
    void cancelar(String motivo) {
        pasarA(EstadoPedido.CANCELADO);
        this.motivoCancelacion = motivo.strip();
    }

    private void pasarA(EstadoPedido nuevo) {
        if (!estado.puedePasarA(nuevo))
            throw new IllegalStateException("Paso no permitido: " + estado.valor + " -> " + nuevo.valor);
        this.estado = nuevo;
    }
}

package com.TiendaFormula1.back.model;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

// Llave compuesta de detalle_pedido (pedido + producto + talla)
@Embeddable
public class DetallePedidoId implements Serializable {

    @Column(name = "pedido_id")
    private Long pedidoId;

    @Column(name = "producto_id")
    private Long productoId;

    @Column(name = "talla_id")
    private Long tallaId;

    public DetallePedidoId() {
    }

    public DetallePedidoId(Long pedidoId, Long productoId, Long tallaId) {
        this.pedidoId = pedidoId;
        this.productoId = productoId;
        this.tallaId = tallaId;
    }

    public Long getPedidoId() {
        return pedidoId;
    }

    public void setPedidoId(Long pedidoId) {
        this.pedidoId = pedidoId;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public Long getTallaId() {
        return tallaId;
    }

    public void setTallaId(Long tallaId) {
        this.tallaId = tallaId;
    }

    // equals y hashCode son necesarios para que JPA compare bien las llaves
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DetallePedidoId that = (DetallePedidoId) o;
        return Objects.equals(pedidoId, that.pedidoId)
                && Objects.equals(productoId, that.productoId)
                && Objects.equals(tallaId, that.tallaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pedidoId, productoId, tallaId);
    }
}
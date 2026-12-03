package com.TiendaFormula1.back.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ProductoTallaId implements Serializable {

    @Column(name = "producto_id")
    private Long productoId;

    @Column(name = "talla_id")
    private Long tallaId;

    public ProductoTallaId() {}

    public ProductoTallaId(Long productoId, Long tallaId) {
        this.productoId = productoId;
        this.tallaId = tallaId;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductoTallaId that = (ProductoTallaId) o;
        return Objects.equals(productoId, that.productoId) && Objects.equals(tallaId, that.tallaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productoId, tallaId);
    }
}
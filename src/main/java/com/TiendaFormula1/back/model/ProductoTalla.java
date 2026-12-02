package com.TiendaFormula1.back.model;

import jakarta.persistence.*;

@Entity
@Table(name = "producto_tallas")
public class ProductoTalla {

    @EmbeddedId
    private ProductoTallaId id;

    @Column(nullable = false)
    private Integer stock;

    public ProductoTalla() {}

    public ProductoTalla(ProductoTallaId id, Integer stock) {
        this.id = id;
        this.stock = stock;
    }

    public ProductoTallaId getId() {
        return id;
    }

    public void setId(ProductoTallaId id) {
        this.id = id;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }
}
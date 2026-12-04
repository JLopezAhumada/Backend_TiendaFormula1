package com.TiendaFormula1.back.dto;

import com.TiendaFormula1.back.model.Producto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ProductoResponse(
        Long id,
        Long categoriaId,
        String categoria,
        Long equipoId,
        String equipo,
        String nombre,
        String descripcion,
        BigDecimal precio,
        String etiqueta,
        String imagen,
        String estado,
        OffsetDateTime creadoEn
) {
    public static ProductoResponse de(Producto p) {
        return new ProductoResponse(
                p.getId(),
                p.getCategoria().getId(),
                p.getCategoria().getNombre(),
                p.getEquipo() != null ? p.getEquipo().getId() : null,
                p.getEquipo() != null ? p.getEquipo().getNombre() : null,
                p.getNombre(),
                p.getDescripcion(),
                p.getPrecio(),
                p.getEtiqueta(),
                p.getImagen(),
                p.getEstado(),
                p.getCreadoEn()
        );
    }
}

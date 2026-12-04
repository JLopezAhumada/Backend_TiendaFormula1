package com.TiendaFormula1.back.dto;

import java.math.BigDecimal;

public record ProductoRequest(
        Long categoriaId,
        Long equipoId,
        String nombre,
        String descripcion,
        BigDecimal precio,
        String etiqueta,
        String imagen,
        String estado
) {}

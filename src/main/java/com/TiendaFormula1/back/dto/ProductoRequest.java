package com.TiendaFormula1.back.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductoRequest(
        Long categoriaId,
        Long equipoId,
        String nombre,
        String descripcion,
        BigDecimal precio,
        String etiqueta,
        String imagen,
        String estado,
        // Todas las fotos en orden: la primera queda como principal. Si no viene, se usa "imagen"
        List<String> imagenes
) {}

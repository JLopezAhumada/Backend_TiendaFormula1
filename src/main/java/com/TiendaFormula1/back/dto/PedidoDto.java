package com.TiendaFormula1.back.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

// Aquí agrupé los objetos que entran y salen de la API de pedidos
public class PedidoDto {

    // Datos para crear un pedido (POST /api/pedidos)
    public record CrearPedido(Integer usuarioId, String ciudad, List<DetalleEntrada> detalles) {
    }

    // Cada producto que viene dentro del pedido
    public record DetalleEntrada(Long productoId, Long tallaId, Integer cantidad, BigDecimal precioUnitario) {
    }

    // Dato para cambiar el estado (PUT /api/pedidos/{id}/estado)
    public record CambioEstado(String estado) {
    }

    // Lo que devolvemos al consultar un pedido
    public record Respuesta(Long id, Integer usuarioId, String estado, String ciudad,
                            BigDecimal total, OffsetDateTime creadoEn, List<DetalleSalida> detalles) {
    }

    public record DetalleSalida(Long productoId, Long tallaId, Integer cantidad,
                                BigDecimal precioUnitario, BigDecimal subtotal) {
    }
}
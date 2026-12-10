package com.TiendaFormula1.back.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

// Aquí agrupé los objetos que entran y salen de la API de pedidos
public class PedidoDto {

    // Datos para crear un pedido (POST /api/pedidos).
    // El usuario sale del token; si mandan usuarioId se ignora
    public record CrearPedido(Integer usuarioId, String ciudad, List<DetalleEntrada> detalles) {
    }

    // Cada producto que viene dentro del pedido.
    // El precio se toma de la base; si mandan precioUnitario se ignora
    public record DetalleEntrada(Long productoId, Long tallaId, Integer cantidad, BigDecimal precioUnitario) {
    }

    // Dato para cambiar el estado (PUT /api/pedidos/{id}/estado)
    public record CambioEstado(String estado) {
    }

    // Lo que devolvemos al consultar un pedido
    public record Respuesta(Long id, Integer usuarioId, Cliente cliente, String estado, String ciudad,
                            BigDecimal total, OffsetDateTime creadoEn, List<DetalleSalida> detalles) {
    }

    // Datos de contacto del cliente, para el panel de administración
    public record Cliente(String nombre, String correo, String telefono, String direccion) {
    }

    public record DetalleSalida(Long productoId, String producto, Long tallaId, String talla, Integer cantidad,
                                BigDecimal precioUnitario, BigDecimal subtotal) {
    }
}
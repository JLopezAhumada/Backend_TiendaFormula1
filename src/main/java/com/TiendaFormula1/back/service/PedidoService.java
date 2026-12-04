package com.TiendaFormula1.back.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.TiendaFormula1.back.dto.PedidoDto;
import com.TiendaFormula1.back.model.DetallePedido;
import com.TiendaFormula1.back.model.DetallePedidoId;
import com.TiendaFormula1.back.model.Pedido;
import com.TiendaFormula1.back.repository.DetallePedidoRepository;
import com.TiendaFormula1.back.repository.PedidoRepository;

import jakarta.persistence.EntityManager;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detalleRepository;
    private final EntityManager entityManager;

    public PedidoService(PedidoRepository pedidoRepository,
                         DetallePedidoRepository detalleRepository,
                         EntityManager entityManager) {
        this.pedidoRepository = pedidoRepository;
        this.detalleRepository = detalleRepository;
        this.entityManager = entityManager;
    }

    // Lista todos los pedidos, o solo los de un estado si lo mandan
    @Transactional(readOnly = true)
    public List<PedidoDto.Respuesta> listar(String estado) {
        List<Pedido> pedidos;
        if (estado == null || estado.isBlank()) {
            pedidos = pedidoRepository.findAll();
        } else {
            pedidos = pedidoRepository.findByEstado(estado.trim().toLowerCase());
        }
        return pedidos.stream().map(this::convertir).toList();
    }

    // Busca un pedido por id
    @Transactional(readOnly = true)
    public PedidoDto.Respuesta obtener(Long id) {
        return convertir(buscar(id));
    }

    // Pedidos de un usuario
    @Transactional(readOnly = true)
    public List<PedidoDto.Respuesta> listarPorUsuario(Integer usuarioId) {
        return pedidoRepository.findByUsuarioId(usuarioId).stream().map(this::convertir).toList();
    }

    // Crea el pedido y sus detalles
    @Transactional
    public PedidoDto.Respuesta crear(PedidoDto.CrearPedido datos) {
        validar(datos);

        // El total es la suma de cantidad * precio de cada detalle
        BigDecimal total = BigDecimal.ZERO;
        for (PedidoDto.DetalleEntrada d : datos.detalles()) {
            total = total.add(d.precioUnitario().multiply(BigDecimal.valueOf(d.cantidad())));
        }

        Pedido pedido = new Pedido();
        pedido.setUsuarioId(datos.usuarioId());
        pedido.setCiudad(datos.ciudad().trim());
        pedido.setEstado("pendiente");
        pedido.setTotal(total);
        pedido = pedidoRepository.save(pedido);

        for (PedidoDto.DetalleEntrada d : datos.detalles()) {
            DetallePedido detalle = new DetallePedido();
            detalle.setId(new DetallePedidoId(pedido.getId(), d.productoId(), d.tallaId()));
            detalle.setCantidad(d.cantidad());
            detalle.setPrecioUnitario(d.precioUnitario());
            detalleRepository.save(detalle);
        }

        // Mando todo a la base y limpio la memoria para que el subtotal
        // (que lo calcula Postgres) llegue bien al volver a consultar
        detalleRepository.flush();
        entityManager.clear();
        return obtener(pedido.getId());
    }

    // Cambia el estado de un pedido
    @Transactional
    public PedidoDto.Respuesta cambiarEstado(Long id, String estado) {
        if (estado == null || estado.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado es obligatorio");
        }
        Pedido pedido = buscar(id);
        pedido.setEstado(estado.trim().toLowerCase());
        return convertir(pedido);
    }

    // Elimina un pedido (los detalles se borran solos por el cascade de la base)
    @Transactional
    public void eliminar(Long id) {
        if (!pedidoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado");
        }
        pedidoRepository.deleteById(id);
    }

    private Pedido buscar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
    }

    // Revisa que los datos del pedido vengan completos
    private void validar(PedidoDto.CrearPedido datos) {
        if (datos == null || datos.usuarioId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuarioId es obligatorio");
        }
        if (datos.ciudad() == null || datos.ciudad().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La ciudad es obligatoria");
        }
        if (datos.detalles() == null || datos.detalles().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El pedido debe tener al menos un producto");
        }
        for (PedidoDto.DetalleEntrada d : datos.detalles()) {
            if (d.productoId() == null || d.tallaId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el producto o la talla");
            }
            if (d.cantidad() == null || d.cantidad() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor a 0");
            }
            if (d.precioUnitario() == null || d.precioUnitario().signum() < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El precio no es válido");
            }
        }
    }

    // Pasa un Pedido (entidad) a la respuesta que ve el cliente
    private PedidoDto.Respuesta convertir(Pedido p) {
        List<PedidoDto.DetalleSalida> detalles = detalleRepository.findByIdPedidoId(p.getId()).stream()
                .map(d -> new PedidoDto.DetalleSalida(
                        d.getId().getProductoId(),
                        d.getId().getTallaId(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getSubtotal()))
                .toList();
        return new PedidoDto.Respuesta(p.getId(), p.getUsuarioId(), p.getEstado(), p.getCiudad(),
                p.getTotal(), p.getCreadoEn(), detalles);
    }
}
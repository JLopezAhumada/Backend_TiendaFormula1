package com.TiendaFormula1.back.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.TiendaFormula1.back.dto.PedidoDto;
import com.TiendaFormula1.back.model.DetallePedido;
import com.TiendaFormula1.back.model.DetallePedidoId;
import com.TiendaFormula1.back.model.Pedido;
import com.TiendaFormula1.back.model.Producto;
import com.TiendaFormula1.back.model.ProductoTalla;
import com.TiendaFormula1.back.model.ProductoTallaId;
import com.TiendaFormula1.back.model.Talla;
import com.TiendaFormula1.back.model.Usuario;
import com.TiendaFormula1.back.repository.DetallePedidoRepository;
import com.TiendaFormula1.back.repository.PedidoRepository;
import com.TiendaFormula1.back.repository.ProductoRepository;
import com.TiendaFormula1.back.repository.ProductoTallaRepository;
import com.TiendaFormula1.back.repository.TallaRepository;
import com.TiendaFormula1.back.repository.UsuarioRepository;

import jakarta.persistence.EntityManager;

@Service
public class PedidoService {

    // Estados que acepta la tienda (los mismos del panel de administración)
    public static final Set<String> ESTADOS = Set.of("pendiente", "enviado", "entregado", "cancelado");

    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detalleRepository;
    private final ProductoRepository productoRepository;
    private final ProductoTallaRepository productoTallaRepository;
    private final TallaRepository tallaRepository;
    private final UsuarioRepository usuarioRepository;
    private final EntityManager entityManager;

    public PedidoService(PedidoRepository pedidoRepository,
                         DetallePedidoRepository detalleRepository,
                         ProductoRepository productoRepository,
                         ProductoTallaRepository productoTallaRepository,
                         TallaRepository tallaRepository,
                         UsuarioRepository usuarioRepository,
                         EntityManager entityManager) {
        this.pedidoRepository = pedidoRepository;
        this.detalleRepository = detalleRepository;
        this.productoRepository = productoRepository;
        this.productoTallaRepository = productoTallaRepository;
        this.tallaRepository = tallaRepository;
        this.usuarioRepository = usuarioRepository;
        this.entityManager = entityManager;
    }

    // Lista todos los pedidos (los más nuevos primero), o solo los de un estado si lo mandan
    @Transactional(readOnly = true)
    public List<PedidoDto.Respuesta> listar(String estado) {
        List<Pedido> pedidos;
        if (estado == null || estado.isBlank()) {
            pedidos = pedidoRepository.findAll();
        } else {
            pedidos = pedidoRepository.findByEstado(estado.trim().toLowerCase());
        }
        return convertirTodos(pedidos);
    }

    // Busca un pedido por id
    @Transactional(readOnly = true)
    public PedidoDto.Respuesta obtener(Long id) {
        return convertirTodos(List.of(buscar(id))).get(0);
    }

    // Pedidos de un usuario
    @Transactional(readOnly = true)
    public List<PedidoDto.Respuesta> listarPorUsuario(Integer usuarioId) {
        return convertirTodos(pedidoRepository.findByUsuarioId(usuarioId));
    }

    // Dueño del pedido (para revisar que un cliente solo vea los suyos)
    @Transactional(readOnly = true)
    public Integer duenoDe(Long id) {
        return buscar(id).getUsuarioId();
    }

    // Crea el pedido y sus detalles.
    // El usuario sale del token y el precio sale de la base: no se confía en lo que mande el navegador.
    // También revisa que haya stock de cada talla y lo descuenta.
    @Transactional
    public PedidoDto.Respuesta crear(Integer usuarioId, PedidoDto.CrearPedido datos) {
        validar(usuarioId, datos);

        // Si el carrito trae el mismo producto y talla en varias líneas se suman,
        // porque en detalle_pedido la llave es (pedido, producto, talla)
        Map<ProductoTallaId, Integer> cantidades = new LinkedHashMap<>();
        for (PedidoDto.DetalleEntrada d : datos.detalles()) {
            cantidades.merge(new ProductoTallaId(d.productoId(), d.tallaId()), d.cantidad(), Integer::sum);
        }

        BigDecimal total = BigDecimal.ZERO;
        Map<ProductoTallaId, BigDecimal> precios = new LinkedHashMap<>();
        for (Map.Entry<ProductoTallaId, Integer> item : cantidades.entrySet()) {
            ProductoTallaId llave = item.getKey();
            int cantidad = item.getValue();

            Producto producto = productoRepository.findById(llave.getProductoId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "El producto " + llave.getProductoId() + " no existe"));
            if (!"activo".equalsIgnoreCase(producto.getEstado())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "\"" + producto.getNombre() + "\" ya no está a la venta");
            }

            ProductoTalla inventario = productoTallaRepository.findById(llave)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                            "\"" + producto.getNombre() + "\" no está disponible en esa talla"));
            if (inventario.getStock() < cantidad) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Solo quedan " + inventario.getStock() + " unidades de \"" + producto.getNombre()
                                + "\" en esa talla");
            }
            inventario.setStock(inventario.getStock() - cantidad);

            precios.put(llave, producto.getPrecio());
            total = total.add(producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
        }

        Pedido pedido = new Pedido();
        pedido.setUsuarioId(usuarioId);
        pedido.setCiudad(datos.ciudad().trim());
        pedido.setEstado("pendiente");
        pedido.setTotal(total);
        pedido = pedidoRepository.save(pedido);

        for (Map.Entry<ProductoTallaId, Integer> item : cantidades.entrySet()) {
            ProductoTallaId llave = item.getKey();
            DetallePedido detalle = new DetallePedido();
            detalle.setId(new DetallePedidoId(pedido.getId(), llave.getProductoId(), llave.getTallaId()));
            detalle.setCantidad(item.getValue());
            detalle.setPrecioUnitario(precios.get(llave));
            detalleRepository.save(detalle);
        }

        // Mando todo a la base y limpio la memoria para que el subtotal
        // (que lo calcula Postgres) llegue bien al volver a consultar
        detalleRepository.flush();
        entityManager.clear();
        return obtener(pedido.getId());
    }

    // Cambia el estado de un pedido.
    // Si se cancela, las unidades vuelven al inventario; un pedido cancelado ya no se puede reabrir.
    @Transactional
    public PedidoDto.Respuesta cambiarEstado(Long id, String estado) {
        if (estado == null || estado.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado es obligatorio");
        }
        String nuevo = estado.trim().toLowerCase();
        if (!ESTADOS.contains(nuevo)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Estado no válido. Usa: pendiente, enviado, entregado o cancelado");
        }
        Pedido pedido = buscar(id);
        if ("cancelado".equals(pedido.getEstado()) && !"cancelado".equals(nuevo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un pedido cancelado no se puede reabrir");
        }
        if ("cancelado".equals(nuevo) && !"cancelado".equals(pedido.getEstado())) {
            devolverStock(pedido.getId());
        }
        pedido.setEstado(nuevo);
        pedidoRepository.flush();
        return obtener(id);
    }

    // Elimina un pedido (los detalles se borran solos por el cascade de la base).
    // Si no estaba cancelado ni entregado, sus unidades vuelven al inventario.
    @Transactional
    public void eliminar(Long id) {
        Pedido pedido = buscar(id);
        if (!"cancelado".equals(pedido.getEstado()) && !"entregado".equals(pedido.getEstado())) {
            devolverStock(id);
        }
        pedidoRepository.delete(pedido);
    }

    private void devolverStock(Long pedidoId) {
        for (DetallePedido d : detalleRepository.findByIdPedidoId(pedidoId)) {
            productoTallaRepository.findById(new ProductoTallaId(d.getId().getProductoId(), d.getId().getTallaId()))
                    .ifPresent(inventario -> inventario.setStock(inventario.getStock() + d.getCantidad()));
        }
    }

    private Pedido buscar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
    }

    // Revisa que los datos del pedido vengan completos
    private void validar(Integer usuarioId, PedidoDto.CrearPedido datos) {
        if (usuarioId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesión para comprar");
        }
        if (datos == null || datos.ciudad() == null || datos.ciudad().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La ciudad es obligatoria");
        }
        if (datos.ciudad().trim().length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La ciudad no puede pasar de 100 caracteres");
        }
        if (datos.detalles() == null || datos.detalles().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El pedido debe tener al menos un producto");
        }
        for (PedidoDto.DetalleEntrada d : datos.detalles()) {
            if (d == null || d.productoId() == null || d.tallaId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el producto o la talla");
            }
            if (d.cantidad() == null || d.cantidad() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor a 0");
            }
        }
    }

    // Pasa los pedidos (entidades) a la respuesta que ve el cliente.
    // Los nombres de cliente, producto y talla se cargan una sola vez para toda la lista.
    private List<PedidoDto.Respuesta> convertirTodos(List<Pedido> pedidos) {
        Map<Integer, Usuario> usuarios = usuarioRepository.findAllById(
                        pedidos.stream().map(Pedido::getUsuarioId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Usuario::getId, Function.identity()));
        Map<Long, String> productos = productoRepository.findAll().stream()
                .collect(Collectors.toMap(Producto::getId, Producto::getNombre));
        Map<Long, String> tallas = tallaRepository.findAll().stream()
                .collect(Collectors.toMap(Talla::getId, Talla::getNombre));

        return pedidos.stream()
                .sorted(Comparator.comparing(Pedido::getCreadoEn, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(p -> convertir(p, usuarios.get(p.getUsuarioId()), productos, tallas))
                .toList();
    }

    private PedidoDto.Respuesta convertir(Pedido p, Usuario u, Map<Long, String> productos, Map<Long, String> tallas) {
        List<PedidoDto.DetalleSalida> detalles = detalleRepository.findByIdPedidoId(p.getId()).stream()
                .map(d -> new PedidoDto.DetalleSalida(
                        d.getId().getProductoId(),
                        productos.get(d.getId().getProductoId()),
                        d.getId().getTallaId(),
                        tallas.get(d.getId().getTallaId()),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getSubtotal()))
                .toList();
        PedidoDto.Cliente cliente = u == null ? null
                : new PedidoDto.Cliente(u.getNombre(), u.getCorreo(), u.getTelefono(), u.getDireccion());
        return new PedidoDto.Respuesta(p.getId(), p.getUsuarioId(), cliente, p.getEstado(), p.getCiudad(),
                p.getTotal(), p.getCreadoEn(), detalles);
    }
}

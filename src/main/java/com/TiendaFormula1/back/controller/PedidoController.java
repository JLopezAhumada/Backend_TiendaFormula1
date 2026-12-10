package com.TiendaFormula1.back.controller;

import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.TiendaFormula1.back.dto.PedidoDto;
import com.TiendaFormula1.back.service.PedidoService;

@RestController
@RequestMapping("/api")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // GET /api/pedidos  o  /api/pedidos?estado=pendiente  (solo administrador)
    @GetMapping("/pedidos")
    @PreAuthorize("hasRole('ADMIN')")
    public List<PedidoDto.Respuesta> listar(@RequestParam(name = "estado", required = false) String estado) {
        return pedidoService.listar(estado);
    }

    // GET /api/pedidos/{id}  (el administrador o el dueño del pedido)
    @GetMapping("/pedidos/{id}")
    public PedidoDto.Respuesta obtener(@PathVariable("id") Long id, Authentication auth) {
        if (!esAdmin(auth) && !String.valueOf(pedidoService.duenoDe(id)).equals(auth.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Este pedido no es tuyo");
        }
        return pedidoService.obtener(id);
    }

    // GET /api/usuarios/{usuarioId}/pedidos  (el administrador o el mismo usuario)
    @GetMapping("/usuarios/{usuarioId}/pedidos")
    @PreAuthorize("hasRole('ADMIN') or #usuarioId.toString() == authentication.name")
    public List<PedidoDto.Respuesta> listarPorUsuario(@PathVariable("usuarioId") Integer usuarioId) {
        return pedidoService.listarPorUsuario(usuarioId);
    }

    // POST /api/pedidos  (el pedido queda a nombre del usuario del token)
    @PostMapping("/pedidos")
    public ResponseEntity<PedidoDto.Respuesta> crear(@RequestBody PedidoDto.CrearPedido datos, Authentication auth) {
        Integer usuarioId = Integer.valueOf(auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crear(usuarioId, datos));
    }

    // PUT /api/pedidos/{id}/estado  (solo administrador)
    @PutMapping("/pedidos/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public PedidoDto.Respuesta cambiarEstado(@PathVariable("id") Long id,
                                             @RequestBody PedidoDto.CambioEstado datos) {
        return pedidoService.cambiarEstado(id, datos.estado());
    }

    // DELETE /api/pedidos/{id}  (solo administrador)
    @DeleteMapping("/pedidos/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable("id") Long id) {
        pedidoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private boolean esAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    // Si el usuario, producto o talla no existen, la base lanza un error. Aquí lo convertimos en 400
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> datosInvalidos(DataIntegrityViolationException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", "El usuario, el producto o la talla no existen"));
    }
}
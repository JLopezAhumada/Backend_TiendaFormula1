package com.TiendaFormula1.back.controller;

import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

import com.TiendaFormula1.back.dto.PedidoDto;
import com.TiendaFormula1.back.service.PedidoService;

@RestController
@RequestMapping("/api")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // GET /api/pedidos  o  /api/pedidos?estado=pendiente
    @GetMapping("/pedidos")
    public List<PedidoDto.Respuesta> listar(@RequestParam(name = "estado", required = false) String estado) {
        return pedidoService.listar(estado);
    }

    // GET /api/pedidos/{id}
    @GetMapping("/pedidos/{id}")
    public PedidoDto.Respuesta obtener(@PathVariable("id") Long id) {
        return pedidoService.obtener(id);
    }

    // GET /api/usuarios/{usuarioId}/pedidos
    @GetMapping("/usuarios/{usuarioId}/pedidos")
    public List<PedidoDto.Respuesta> listarPorUsuario(@PathVariable("usuarioId") Integer usuarioId) {
        return pedidoService.listarPorUsuario(usuarioId);
    }

    // POST /api/pedidos
    @PostMapping("/pedidos")
    public ResponseEntity<PedidoDto.Respuesta> crear(@RequestBody PedidoDto.CrearPedido datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crear(datos));
    }

    // PUT /api/pedidos/{id}/estado
    @PutMapping("/pedidos/{id}/estado")
    public PedidoDto.Respuesta cambiarEstado(@PathVariable("id") Long id,
                                             @RequestBody PedidoDto.CambioEstado datos) {
        return pedidoService.cambiarEstado(id, datos.estado());
    }

    // DELETE /api/pedidos/{id}
    @DeleteMapping("/pedidos/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") Long id) {
        pedidoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Si el usuario, producto o talla no existen, la base lanza un error. Aquí lo convertimos en 400
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> datosInvalidos(DataIntegrityViolationException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", "El usuario, el producto o la talla no existen"));
    }
}
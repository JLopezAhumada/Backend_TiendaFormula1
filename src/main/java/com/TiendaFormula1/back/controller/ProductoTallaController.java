package com.TiendaFormula1.back.controller;

import com.TiendaFormula1.back.model.ProductoTalla;
import com.TiendaFormula1.back.model.ProductoTallaId;
import com.TiendaFormula1.back.repository.ProductoTallaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ProductoTallaController {

    @Autowired
    private ProductoTallaRepository productoTallaRepository;

    // 1. GET /api/productos/{productoId}/tallas
    @GetMapping("/productos/{productoId}/tallas")
    public ResponseEntity<List<ProductoTalla>> obtenerTallasPorProducto(@PathVariable Long productoId) {
        List<ProductoTalla> tallas = productoTallaRepository.findByIdProductoId(productoId);
        return ResponseEntity.ok(tallas);
    }

    // 2. POST /api/producto-tallas
    @PostMapping("/producto-tallas")
    public ResponseEntity<ProductoTalla> crearProductoTalla(@RequestBody ProductoTalla productoTalla) {
        ProductoTalla guardado = productoTallaRepository.save(productoTalla);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    // 3. PUT /api/producto-tallas (actualizar stock)
    @PutMapping("/producto-tallas")
    public ResponseEntity<ProductoTalla> actualizarStock(@RequestBody ProductoTalla datosActualizados) {
        if (datosActualizados.getId() == null) {
            return ResponseEntity.badRequest().build();
        }

        Optional<ProductoTalla> existente = productoTallaRepository.findById(datosActualizados.getId());
        if (existente.isPresent()) {
            ProductoTalla registro = existente.get();
            registro.setStock(datosActualizados.getStock());
            return ResponseEntity.ok(productoTallaRepository.save(registro));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // 4. DELETE /api/producto-tallas/{productoId}/{tallaId}
    @DeleteMapping("/producto-tallas/{productoId}/{tallaId}")
    public ResponseEntity<Void> eliminarProductoTalla(@PathVariable Long productoId, @PathVariable Long tallaId) {
        ProductoTallaId id = new ProductoTallaId(productoId, tallaId);
        if (productoTallaRepository.existsById(id)) {
            productoTallaRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
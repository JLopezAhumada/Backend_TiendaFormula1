package com.TiendaFormula1.back.controller;

import com.TiendaFormula1.back.dto.ProductoRequest;
import com.TiendaFormula1.back.dto.ProductoResponse;
import com.TiendaFormula1.back.model.Categoria;
import com.TiendaFormula1.back.model.Equipo;
import com.TiendaFormula1.back.model.Producto;
import com.TiendaFormula1.back.repository.ProductoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Predicate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoController {

    private final ProductoRepository productoRepository;
    private final EntityManager em;

    public ProductoController(ProductoRepository productoRepository, EntityManager em) {
        this.productoRepository = productoRepository;
        this.em = em;
    }

    // GET /api/productos?categoriaId=&equipoId=&estado=&nombre=
    @GetMapping
    public List<ProductoResponse> listar(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long equipoId,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String nombre) {

        Specification<Producto> filtros = (root, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            if (categoriaId != null) {
                condiciones.add(cb.equal(root.get("categoria").get("id"), categoriaId));
            }
            if (equipoId != null) {
                condiciones.add(cb.equal(root.get("equipo").get("id"), equipoId));
            }
            if (estado != null && !estado.isBlank()) {
                condiciones.add(cb.equal(root.get("estado"), estado));
            }
            if (nombre != null && !nombre.isBlank()) {
                condiciones.add(cb.like(cb.lower(root.get("nombre")),
                        "%" + nombre.toLowerCase() + "%"));
            }
            return cb.and(condiciones.toArray(new Predicate[0]));
        };

        return productoRepository.findAll(filtros, Sort.by("id")).stream()
                .map(ProductoResponse::de)
                .toList();
    }

    // GET /api/productos/{id}
    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return ProductoResponse.de(buscar(id));
    }

    // POST /api/productos
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(@RequestBody ProductoRequest req) {
        Producto producto = new Producto();
        aplicar(producto, req);
        return ProductoResponse.de(productoRepository.save(producto));
    }

    // PUT /api/productos/{id}
    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @RequestBody ProductoRequest req) {
        Producto producto = buscar(id);
        aplicar(producto, req);
        return ProductoResponse.de(productoRepository.save(producto));
    }

    // DELETE /api/productos/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        if (!productoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado");
        }
        try {
            productoRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El producto tiene pedidos asociados y no se puede eliminar");
        }
    }

    private Producto buscar(Long id) {
        return productoRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    private void aplicar(Producto producto, ProductoRequest req) {
        if (req.nombre() == null || req.nombre().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        }
        if (req.precio() == null || req.precio().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El precio es obligatorio y no puede ser negativo");
        }
        if (req.imagen() == null || req.imagen().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La imagen del producto es obligatoria");
        }
        if (req.categoriaId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría es obligatoria");
        }

        Categoria categoria = em.find(Categoria.class, req.categoriaId());
        if (categoria == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría no existe");
        }
        Equipo equipo = null;
        if (req.equipoId() != null) {
            equipo = em.find(Equipo.class, req.equipoId());
            if (equipo == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El equipo no existe");
            }
        }

        producto.setCategoria(categoria);
        producto.setEquipo(equipo);
        producto.setNombre(req.nombre().trim());
        producto.setDescripcion(req.descripcion());
        producto.setPrecio(req.precio());
        producto.setEtiqueta(req.etiqueta());
        producto.setImagen(req.imagen());
        if (req.estado() != null && !req.estado().isBlank()) {
            producto.setEstado(req.estado());
        }
    }
}

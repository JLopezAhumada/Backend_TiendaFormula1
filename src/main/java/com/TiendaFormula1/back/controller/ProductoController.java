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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoController {

    private static final int MAX_IMAGENES = 6;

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

        // Se cuentan las fotos con una sola consulta para no cargar las fotos de cada producto
        Map<Long, Integer> extras = new HashMap<>();
        em.createQuery("select p.id, size(p.imagenesExtra) from Producto p", Object[].class)
                .getResultList()
                .forEach(fila -> extras.put((Long) fila[0], ((Number) fila[1]).intValue()));

        return productoRepository.findAll(filtros, Sort.by("id")).stream()
                .map(p -> ProductoResponse.de(p, extras.getOrDefault(p.getId(), 0)))
                .toList();
    }

    // GET /api/productos/{id}
    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return ProductoResponse.de(buscar(id));
    }

    // GET /api/productos/{id}/imagenes: todas las fotos, empezando por la principal
    @GetMapping("/{id}/imagenes")
    public List<String> imagenes(@PathVariable Long id) {
        Producto producto = buscar(id);
        List<String> todas = new ArrayList<>();
        if (producto.getImagen() != null) {
            todas.add(producto.getImagen());
        }
        todas.addAll(producto.getImagenesExtra());
        return todas;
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
        List<String> imagenes = req.imagenes() != null
                ? req.imagenes().stream().filter(url -> url != null && !url.isBlank()).toList()
                : null;
        String principal = imagenes != null ? (imagenes.isEmpty() ? null : imagenes.get(0)) : req.imagen();
        if (principal == null || principal.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La imagen del producto es obligatoria");
        }
        if (imagenes != null && imagenes.size() > MAX_IMAGENES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Un producto puede tener máximo " + MAX_IMAGENES + " fotos");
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
        producto.setImagen(principal);
        // Si solo mandan "imagen" (versión anterior) se conservan las fotos adicionales que ya tenía
        if (imagenes != null) {
            producto.getImagenesExtra().clear();
            producto.getImagenesExtra().addAll(imagenes.subList(1, imagenes.size()));
        }
        if (req.estado() != null && !req.estado().isBlank()) {
            producto.setEstado(req.estado());
        }
    }
}

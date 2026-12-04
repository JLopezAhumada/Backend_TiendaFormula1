package com.TiendaFormula1.back.controller;

import com.TiendaFormula1.back.model.Talla;
import com.TiendaFormula1.back.repository.TallaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/tallas")
public class TallaController {

    private final TallaRepository tallaRepository;

    public TallaController(TallaRepository tallaRepository) {
        this.tallaRepository = tallaRepository;
    }

    // GET /api/tallas (ordenadas por el campo orden)
    @GetMapping
    public List<Talla> listar() {
        return tallaRepository.findAllByOrderByOrdenAscIdAsc();
    }

    // GET /api/tallas/{id}
    @GetMapping("/{id}")
    public Talla obtener(@PathVariable Long id) {
        return buscar(id);
    }

    // POST /api/tallas
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Talla crear(@RequestBody Talla datos) {
        String nombre = validarNombre(datos.getNombre());
        if (tallaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una talla con ese nombre");
        }
        Talla talla = new Talla();
        talla.setNombre(nombre);
        talla.setOrden(datos.getOrden() != null ? datos.getOrden() : 0);
        return tallaRepository.save(talla);
    }

    // PUT /api/tallas/{id}
    @PutMapping("/{id}")
    public Talla actualizar(@PathVariable Long id, @RequestBody Talla datos) {
        Talla talla = buscar(id);
        String nombre = validarNombre(datos.getNombre());
        if (tallaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una talla con ese nombre");
        }
        talla.setNombre(nombre);
        if (datos.getOrden() != null) {
            talla.setOrden(datos.getOrden());
        }
        return tallaRepository.save(talla);
    }

    // DELETE /api/tallas/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        if (!tallaRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Talla no encontrada");
        }
        try {
            tallaRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La talla tiene registros asociados y no se puede eliminar");
        }
    }

    private Talla buscar(Long id) {
        return tallaRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Talla no encontrada"));
    }

    private String validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        }
        if (nombre.trim().length() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre no puede pasar de 10 caracteres");
        }
        return nombre.trim();
    }
}

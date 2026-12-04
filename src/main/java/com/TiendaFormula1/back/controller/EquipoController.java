package com.TiendaFormula1.back.controller;

import com.TiendaFormula1.back.model.Equipo;
import com.TiendaFormula1.back.repository.EquipoRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/equipos")
public class EquipoController {

    private final EquipoRepository equipoRepository;

    public EquipoController(EquipoRepository equipoRepository) {
        this.equipoRepository = equipoRepository;
    }

    // GET /api/equipos
    @GetMapping
    public List<Equipo> listar() {
        return equipoRepository.findAll(Sort.by("id"));
    }

    // GET /api/equipos/{id}
    @GetMapping("/{id}")
    public Equipo obtener(@PathVariable Long id) {
        return buscar(id);
    }

    // POST /api/equipos
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Equipo crear(@RequestBody Equipo datos) {
        String nombre = validarNombre(datos.getNombre());
        if (equipoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un equipo con ese nombre");
        }
        Equipo equipo = new Equipo();
        equipo.setNombre(nombre);
        return equipoRepository.save(equipo);
    }

    // PUT /api/equipos/{id}
    @PutMapping("/{id}")
    public Equipo actualizar(@PathVariable Long id, @RequestBody Equipo datos) {
        Equipo equipo = buscar(id);
        String nombre = validarNombre(datos.getNombre());
        if (equipoRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un equipo con ese nombre");
        }
        equipo.setNombre(nombre);
        return equipoRepository.save(equipo);
    }

    // DELETE /api/equipos/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        if (!equipoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipo no encontrado");
        }
        try {
            equipoRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El equipo tiene registros asociados y no se puede eliminar");
        }
    }

    private Equipo buscar(Long id) {
        return equipoRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipo no encontrado"));
    }

    private String validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        }
        if (nombre.trim().length() > 80) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre no puede pasar de 80 caracteres");
        }
        return nombre.trim();
    }
}

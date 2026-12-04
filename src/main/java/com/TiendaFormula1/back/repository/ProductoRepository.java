package com.TiendaFormula1.back.repository;

import com.TiendaFormula1.back.model.Producto;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository
        extends JpaRepository<Producto, Long>, JpaSpecificationExecutor<Producto> {

    // Búsquedas simples (CRUD lo da JpaRepository)
    @EntityGraph(attributePaths = {"categoria", "equipo"})
    List<Producto> findByCategoriaId(Long categoriaId);

    @EntityGraph(attributePaths = {"categoria", "equipo"})
    List<Producto> findByEquipoId(Long equipoId);

    @EntityGraph(attributePaths = {"categoria", "equipo"})
    List<Producto> findByEstado(String estado);

    @EntityGraph(attributePaths = {"categoria", "equipo"})
    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    // Cargan categoría y equipo en la misma consulta (evita LazyInitializationException)
    @Override
    @EntityGraph(attributePaths = {"categoria", "equipo"})
    Optional<Producto> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"categoria", "equipo"})
    List<Producto> findAll(Specification<Producto> spec, Sort sort);
}

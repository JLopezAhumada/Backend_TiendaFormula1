package com.TiendaFormula1.back.repository;

import com.TiendaFormula1.back.model.ProductoTalla;
import com.TiendaFormula1.back.model.ProductoTallaId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoTallaRepository extends JpaRepository<ProductoTalla, ProductoTallaId> {

    // Consulta todas las tallas disponibles para un producto específico
    List<ProductoTalla> findByIdProductoId(Long productoId);
}
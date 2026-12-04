package com.TiendaFormula1.back.repository;

import com.TiendaFormula1.back.model.Talla;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TallaRepository extends JpaRepository<Talla, Long> {

    // Tallas en el orden de la tienda (S, M, L, XL...)
    List<Talla> findAllByOrderByOrdenAscIdAsc();

    // Para no repetir nombres (la columna es UNIQUE en la base de datos)
    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}

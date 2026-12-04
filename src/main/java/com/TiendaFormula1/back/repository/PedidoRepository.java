package com.TiendaFormula1.back.repository;

import com.TiendaFormula1.back.model.Pedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Pedidos de un usuario
    List<Pedido> findByUsuarioId(Integer usuarioId);

    // Pedidos filtrados por estado
    List<Pedido> findByEstado(String estado);
}
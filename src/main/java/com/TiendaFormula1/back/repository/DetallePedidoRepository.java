package com.TiendaFormula1.back.repository;

import com.TiendaFormula1.back.model.DetallePedido;
import com.TiendaFormula1.back.model.DetallePedidoId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, DetallePedidoId> {

    // Todos los detalles de un pedido (busca por el pedidoId dentro de la llave compuesta)
    List<DetallePedido> findByIdPedidoId(Long pedidoId);
}
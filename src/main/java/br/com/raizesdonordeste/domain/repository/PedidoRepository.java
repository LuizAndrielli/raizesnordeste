package br.com.raizesdonordeste.domain.repository;

import br.com.raizesdonordeste.domain.entity.Pedido;
import br.com.raizesdonordeste.domain.enums.CanalPedido;
import br.com.raizesdonordeste.domain.enums.StatusPedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface PedidoRepository extends JpaRepository<Pedido, UUID> {

    /**
     * Lista pedidos com filtros opcionais por canal e status, suportando
     * paginação conforme requisito de multicanalidade (ex.: ?canalPedido=TOTEM).
     */
    @Query("select p from Pedido p where " +
            "(:canalPedido is null or p.canalPedido = :canalPedido) and " +
            "(:status is null or p.status = :status)")
    Page<Pedido> buscarComFiltros(CanalPedido canalPedido, StatusPedido status, Pageable pageable);
}

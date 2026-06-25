package br.com.raizesdonordeste.domain.repository;

import br.com.raizesdonordeste.domain.entity.ItemPedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, UUID> {
}

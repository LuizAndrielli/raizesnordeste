package br.com.raizesdonordeste.domain.repository;

import br.com.raizesdonordeste.domain.entity.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PagamentoRepository extends JpaRepository<Pagamento, UUID> {
    Optional<Pagamento> findByPedidoId(UUID pedidoId);
}

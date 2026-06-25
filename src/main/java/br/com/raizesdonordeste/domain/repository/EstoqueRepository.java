package br.com.raizesdonordeste.domain.repository;

import br.com.raizesdonordeste.domain.entity.Estoque;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EstoqueRepository extends JpaRepository<Estoque, UUID> {

    Optional<Estoque> findByUnidadeIdAndProdutoId(UUID unidadeId, UUID produtoId);

    List<Estoque> findByUnidadeId(UUID unidadeId);

    /**
     * Busca o estoque com lock pessimista para evitar condições de corrida
     * durante a verificação e reserva de estoque na criação de pedidos.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Estoque e where e.unidade.id = :unidadeId and e.produto.id = :produtoId")
    Optional<Estoque> findByUnidadeIdAndProdutoIdForUpdate(UUID unidadeId, UUID produtoId);
}

package br.com.raizesdonordeste.domain.repository;

import br.com.raizesdonordeste.domain.entity.MovimentacaoEstoque;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, UUID> {
    List<MovimentacaoEstoque> findByEstoqueId(UUID estoqueId);
}

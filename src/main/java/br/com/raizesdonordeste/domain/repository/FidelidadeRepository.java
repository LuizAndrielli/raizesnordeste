package br.com.raizesdonordeste.domain.repository;

import br.com.raizesdonordeste.domain.entity.Fidelidade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FidelidadeRepository extends JpaRepository<Fidelidade, UUID> {
    Optional<Fidelidade> findByClienteId(UUID clienteId);
}

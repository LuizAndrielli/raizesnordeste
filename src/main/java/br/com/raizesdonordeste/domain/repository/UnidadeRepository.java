package br.com.raizesdonordeste.domain.repository;

import br.com.raizesdonordeste.domain.entity.Unidade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UnidadeRepository extends JpaRepository<Unidade, UUID> {
}

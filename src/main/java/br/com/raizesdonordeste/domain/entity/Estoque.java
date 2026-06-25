package br.com.raizesdonordeste.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representa o saldo de estoque de um produto em uma unidade específica.
 * Cada unidade controla seu próprio estoque de forma independente.
 */
@Entity
@Table(name = "estoque", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"unidade_id", "produto_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Estoque {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidade_id", nullable = false)
    private Unidade unidade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @Column(nullable = false)
    private int quantidade;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    @PrePersist
    @PreUpdate
    public void atualizarTimestamp() {
        atualizadoEm = LocalDateTime.now();
    }

    /**
     * Verifica se há quantidade suficiente em estoque para a quantidade solicitada.
     */
    public boolean possuiQuantidadeSuficiente(int quantidadeSolicitada) {
        return this.quantidade >= quantidadeSolicitada;
    }

    /**
     * Remove (reserva) a quantidade do estoque após confirmação do pedido.
     */
    public void reservar(int quantidadeSolicitada) {
        if (!possuiQuantidadeSuficiente(quantidadeSolicitada)) {
            throw new IllegalStateException("Quantidade insuficiente em estoque");
        }
        this.quantidade -= quantidadeSolicitada;
    }

    /**
     * Repõe (entrada) a quantidade no estoque.
     */
    public void repor(int quantidadeReposta) {
        this.quantidade += quantidadeReposta;
    }
}

package br.com.raizesdonordeste.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representa o saldo de pontos do programa de fidelização de um cliente.
 * A participação exige consentimento explícito (LGPD), registrado na entidade Usuario.
 */
@Entity
@Table(name = "fidelidade")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Fidelidade {

    /** Pontos concedidos por cada R$ 1,00 gasto. */
    public static final BigDecimal TAXA_PONTOS_POR_REAL = BigDecimal.ONE;

    @Id
    @GeneratedValue
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false, unique = true)
    private Usuario cliente;

    @Column(name = "pontos_saldo", nullable = false)
    private int pontosSaldo;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    @PrePersist
    @PreUpdate
    public void atualizarTimestamp() {
        atualizadoEm = LocalDateTime.now();
    }

    /**
     * Acumula pontos proporcionalmente ao valor gasto no pedido.
     * Regra: 1 ponto por R$ 1,00 (arredondado para baixo).
     */
    public void acumularPontos(BigDecimal valorPedido) {
        int pontos = valorPedido
                .multiply(TAXA_PONTOS_POR_REAL)
                .setScale(0, RoundingMode.DOWN)
                .intValueExact();
        this.pontosSaldo += pontos;
    }

    /**
     * Resgata pontos do saldo. Lança exceção se o saldo for insuficiente.
     */
    public void resgatar(int pontos) {
        if (pontos > this.pontosSaldo) {
            throw new IllegalStateException("Saldo de pontos insuficiente para resgate");
        }
        this.pontosSaldo -= pontos;
    }

    public int consultarSaldo() {
        return this.pontosSaldo;
    }
}

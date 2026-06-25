package br.com.raizesdonordeste.domain.entity;

import br.com.raizesdonordeste.domain.enums.CanalPedido;
import br.com.raizesdonordeste.domain.enums.FormaPagamento;
import br.com.raizesdonordeste.domain.enums.StatusPedido;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Representa um pedido realizado por um cliente em uma unidade da rede.
 * Possui o campo canalPedido (multicanalidade) e segue um ciclo de vida
 * controlado por StatusPedido.
 */
@Entity
@Table(name = "pedidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pedido {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Usuario cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidade_id", nullable = false)
    private Unidade unidade;

    @Enumerated(EnumType.STRING)
    @Column(name = "canal_pedido", nullable = false)
    private CanalPedido canalPedido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPedido status;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pagamento", nullable = false)
    private FormaPagamento formaPagamento;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ItemPedido> itens = new ArrayList<>();

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    @PrePersist
    public void prePersist() {
        LocalDateTime agora = LocalDateTime.now();
        if (criadoEm == null) {
            criadoEm = agora;
        }
        atualizadoEm = agora;
        if (status == null) {
            status = StatusPedido.AGUARDANDO_PAGAMENTO;
        }
    }

    @PreUpdate
    public void preUpdate() {
        atualizadoEm = LocalDateTime.now();
    }

    /**
     * Adiciona um item ao pedido, mantendo o relacionamento bidirecional.
     */
    public void adicionarItem(ItemPedido item) {
        item.setPedido(this);
        this.itens.add(item);
    }

    /**
     * Calcula o valor total do pedido com base nos itens (quantidade x preço unitário).
     */
    public BigDecimal calcularTotal() {
        return itens.stream()
                .map(ItemPedido::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Atualiza o status do pedido validando as transições permitidas.
     * Lança IllegalStateException caso a transição não seja permitida.
     */
    public void atualizarStatus(StatusPedido novoStatus) {
        if (!transicaoPermitida(this.status, novoStatus)) {
            throw new IllegalStateException(
                    "Transição de status não permitida: " + this.status + " -> " + novoStatus);
        }
        this.status = novoStatus;
    }

    private boolean transicaoPermitida(StatusPedido atual, StatusPedido novo) {
        return switch (atual) {
            case AGUARDANDO_PAGAMENTO -> novo == StatusPedido.PAGO || novo == StatusPedido.CANCELADO;
            case PAGO -> novo == StatusPedido.EM_PREPARO || novo == StatusPedido.CANCELADO;
            case EM_PREPARO -> novo == StatusPedido.PRONTO;
            case PRONTO -> novo == StatusPedido.ENTREGUE;
            case ENTREGUE, CANCELADO -> false;
        };
    }

    /**
     * Cancela o pedido. Permitido apenas enquanto o pedido aguarda pagamento.
     */
    public void cancelar() {
        atualizarStatus(StatusPedido.CANCELADO);
    }
}

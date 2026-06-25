package br.com.raizesdonordeste.domain.entity;

import br.com.raizesdonordeste.domain.enums.StatusPagamento;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representa o registro de pagamento de um pedido.
 * O pagamento é desacoplado do pedido: o sistema apenas solicita,
 * recebe a confirmação/negativa do gateway externo (mock) e registra o resultado.
 */
@Entity
@Table(name = "pagamentos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pagamento {

    @Id
    @GeneratedValue
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false, unique = true)
    private Pedido pedido;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPagamento status;

    @Column(name = "gateway_response", length = 1000)
    private String gatewayResponse;

    @Column(name = "transaction_id")
    private String transactionId;

    @Column(name = "processado_em")
    private LocalDateTime processadoEm;

    @PrePersist
    public void prePersist() {
        if (processadoEm == null) {
            processadoEm = LocalDateTime.now();
        }
        if (status == null) {
            status = StatusPagamento.PENDENTE;
        }
    }

    public void confirmar(String transactionId, String gatewayResponse) {
        this.status = StatusPagamento.APROVADO;
        this.transactionId = transactionId;
        this.gatewayResponse = gatewayResponse;
        this.processadoEm = LocalDateTime.now();
    }

    public void recusar(String gatewayResponse) {
        this.status = StatusPagamento.RECUSADO;
        this.gatewayResponse = gatewayResponse;
        this.processadoEm = LocalDateTime.now();
    }
}

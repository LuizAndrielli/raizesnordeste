package br.com.raizesdonordeste.infrastructure.integration;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

import java.util.Random;
import java.util.UUID;

/**
 * Simulação (mock) do gateway externo de pagamento.
 *
 * Conforme o estudo de caso, o sistema não processa pagamentos diretamente.
 * Ele apenas solicita ao gateway, recebe o resultado e registra.
 * Esta classe simula esse comportamento sem dependência de provedores reais.
 *
 * Comportamento: aprova 80% dos pagamentos e recusa 20% aleatoriamente.
 */
@Component
public class GatewayPagamentoMockClient {

    private final Random random = new Random();

    public RespostaPagamentoMock processar(UUID pedidoId, BigDecimal valor, String formaPagamento) {
        boolean aprovado = random.nextInt(10) < 8; // 80% de aprovação

        if (aprovado) {
            return RespostaPagamentoMock.builder()
                    .aprovado(true)
                    .transactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                    .mensagem("Pagamento aprovado pelo gateway")
                    .gatewayResponse(buildResponse("APROVADO", pedidoId, valor))
                    .build();
        } else {
            return RespostaPagamentoMock.builder()
                    .aprovado(false)
                    .transactionId(null)
                    .mensagem("Pagamento recusado pelo gateway: saldo insuficiente")
                    .gatewayResponse(buildResponse("RECUSADO", pedidoId, valor))
                    .build();
        }
    }

    private String buildResponse(String status, UUID pedidoId, BigDecimal valor) {
        return String.format(
                "{\"gateway\":\"MOCK\",\"status\":\"%s\",\"pedidoId\":\"%s\",\"valor\":%.2f}",
                status, pedidoId, valor
        );
    }

    public record RespostaPagamentoMock(
            boolean aprovado,
            String transactionId,
            String mensagem,
            String gatewayResponse
    ) {
        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private boolean aprovado;
            private String transactionId;
            private String mensagem;
            private String gatewayResponse;

            public Builder aprovado(boolean v)        { this.aprovado = v; return this; }
            public Builder transactionId(String v)    { this.transactionId = v; return this; }
            public Builder mensagem(String v)         { this.mensagem = v; return this; }
            public Builder gatewayResponse(String v)  { this.gatewayResponse = v; return this; }
            public RespostaPagamentoMock build() {
                return new RespostaPagamentoMock(aprovado, transactionId, mensagem, gatewayResponse);
            }
        }
    }
}

package br.com.raizesdonordeste.domain.enums;

/**
 * Forma de pagamento informada na criação do pedido.
 * No contexto deste projeto, todas as formas são processadas
 * via gateway externo simulado (mock).
 */
public enum FormaPagamento {
    PIX,
    CARTAO_CREDITO,
    CARTAO_DEBITO,
    MOCK
}

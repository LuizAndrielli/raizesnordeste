package br.com.raizesdonordeste.domain.enums;

/**
 * Ciclo de vida do pedido.
 * Transições esperadas:
 * AGUARDANDO_PAGAMENTO -> PAGO -> EM_PREPARO -> PRONTO -> ENTREGUE
 * AGUARDANDO_PAGAMENTO -> CANCELADO (somente antes do pagamento)
 */
public enum StatusPedido {
    AGUARDANDO_PAGAMENTO,
    PAGO,
    EM_PREPARO,
    PRONTO,
    ENTREGUE,
    CANCELADO
}

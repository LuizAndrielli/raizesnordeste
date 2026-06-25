package br.com.raizesdonordeste.application.service;

import br.com.raizesdonordeste.domain.entity.*;
import br.com.raizesdonordeste.domain.enums.CanalPedido;
import br.com.raizesdonordeste.domain.enums.StatusPedido;
import br.com.raizesdonordeste.domain.repository.*;
import br.com.raizesdonordeste.infrastructure.audit.AuditService;
import br.com.raizesdonordeste.infrastructure.integration.GatewayPagamentoMockClient;
import br.com.raizesdonordeste.infrastructure.integration.GatewayPagamentoMockClient.RespostaPagamentoMock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Orquestra o fluxo crítico do sistema:
 * Criar pedido → Verificar estoque → Solicitar pagamento mock → Atualizar status.
 * É o caso de uso de maior valor de negócio da rede Raízes do Nordeste.
 */
@Service
public class PedidoService {

    private final PedidoRepository           pedidoRepository;
    private final ProdutoRepository          produtoRepository;
    private final UnidadeRepository          unidadeRepository;
    private final UsuarioRepository          usuarioRepository;
    private final PagamentoRepository        pagamentoRepository;
    private final EstoqueService             estoqueService;
    private final FidelidadeService          fidelidadeService;
    private final GatewayPagamentoMockClient gatewayMock;
    private final AuditService               auditService;

    public PedidoService(PedidoRepository pedidoRepository,
                         ProdutoRepository produtoRepository,
                         UnidadeRepository unidadeRepository,
                         UsuarioRepository usuarioRepository,
                         PagamentoRepository pagamentoRepository,
                         EstoqueService estoqueService,
                         FidelidadeService fidelidadeService,
                         GatewayPagamentoMockClient gatewayMock,
                         AuditService auditService) {
        this.pedidoRepository  = pedidoRepository;
        this.produtoRepository = produtoRepository;
        this.unidadeRepository = unidadeRepository;
        this.usuarioRepository = usuarioRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.estoqueService    = estoqueService;
        this.fidelidadeService = fidelidadeService;
        this.gatewayMock       = gatewayMock;
        this.auditService      = auditService;
    }

    public record ItemPedidoRequest(UUID produtoId, int quantidade) {}
    public record CriarPedidoRequest(UUID unidadeId, UUID clienteId,
                                      CanalPedido canalPedido,
                                      List<ItemPedidoRequest> itens,
                                      String formaPagamento) {}

    /**
     * Fluxo A completo:
     * 1. Valida unidade e produtos
     * 2. Verifica e reserva estoque (lock pessimista)
     * 3. Cria e persiste o pedido
     * 4. Solicita pagamento ao gateway mock
     * 5. Atualiza status (PAGO ou mantém AGUARDANDO_PAGAMENTO)
     * 6. Acumula pontos de fidelidade se aprovado
     * 7. Registra auditoria
     */
    @Transactional
    public Pedido criarPedido(CriarPedidoRequest request) {
        Unidade unidade = unidadeRepository.findById(request.unidadeId())
                .orElseThrow(() -> new IllegalArgumentException("UNIDADE_NAO_ENCONTRADA"));

        Usuario cliente = null;
        if (request.clienteId() != null) {
            cliente = usuarioRepository.findById(request.clienteId())
                    .orElseThrow(() -> new IllegalArgumentException("CLIENTE_NAO_ENCONTRADO"));
        }

        // Monta itens e verifica produtos
        List<EstoqueService.ItemVerificacao> itensVerificacao = request.itens().stream()
                .map(i -> new EstoqueService.ItemVerificacao(i.produtoId(), i.quantidade()))
                .toList();

        // Verifica e reserva estoque (lança exceção se insuficiente)
        estoqueService.verificarEReservar(request.unidadeId(), itensVerificacao);

        // Monta a entidade Pedido
        Pedido pedido = Pedido.builder()
                .unidade(unidade)
                .cliente(cliente)
                .canalPedido(request.canalPedido())
                .status(StatusPedido.AGUARDANDO_PAGAMENTO)
                .formaPagamento(br.com.raizesdonordeste.domain.enums.FormaPagamento
                        .valueOf(request.formaPagamento()))
                .total(BigDecimal.ZERO)
                .build();

        // Adiciona itens ao pedido
        for (ItemPedidoRequest itemReq : request.itens()) {
            Produto produto = produtoRepository.findById(itemReq.produtoId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "PRODUTO_NAO_ENCONTRADO:" + itemReq.produtoId()));

            if (!produto.estaDisponivel()) {
                throw new IllegalStateException("PRODUTO_INDISPONIVEL:" + produto.getNome());
            }

            ItemPedido item = ItemPedido.builder()
                    .produto(produto)
                    .quantidade(itemReq.quantidade())
                    .precoUnitario(produto.getPreco())
                    .build();
            pedido.adicionarItem(item);
        }

        pedido.setTotal(pedido.calcularTotal());
        pedido = pedidoRepository.save(pedido);

        // Solicita pagamento ao gateway mock
        RespostaPagamentoMock resposta = gatewayMock.processar(
                pedido.getId(), pedido.getTotal(), request.formaPagamento());

        Pagamento pagamento = Pagamento.builder()
                .pedido(pedido)
                .valor(pedido.getTotal())
                .build();

        if (resposta.aprovado()) {
            pagamento.confirmar(resposta.transactionId(), resposta.gatewayResponse());
            pedido.atualizarStatus(StatusPedido.PAGO);

            // Acumula pontos de fidelidade
            if (cliente != null) {
                fidelidadeService.acumularPontos(cliente.getId(), pedido.getTotal(), pedido);
            }
        } else {
            pagamento.recusar(resposta.gatewayResponse());
        }

        pagamentoRepository.save(pagamento);
        pedido = pedidoRepository.save(pedido);

        auditService.registrar("CRIAR_PEDIDO", "PEDIDO", pedido.getId(),
                String.format("{\"canal\":\"%s\",\"status\":\"%s\",\"total\":%.2f}",
                        pedido.getCanalPedido(), pedido.getStatus(), pedido.getTotal()));

        return pedido;
    }

    @Transactional
    public Pedido atualizarStatus(UUID pedidoId, StatusPedido novoStatus) {
        Pedido pedido = buscarPorId(pedidoId);
        StatusPedido statusAnterior = pedido.getStatus();

        pedido.atualizarStatus(novoStatus);
        pedido = pedidoRepository.save(pedido);

        // Acumula pontos ao entregar
        if (novoStatus == StatusPedido.ENTREGUE && pedido.getCliente() != null) {
            fidelidadeService.acumularPontos(
                    pedido.getCliente().getId(), pedido.getTotal(), pedido);
        }

        auditService.registrar("ATUALIZAR_STATUS_PEDIDO", "PEDIDO", pedidoId,
                String.format("{\"de\":\"%s\",\"para\":\"%s\"}", statusAnterior, novoStatus));

        return pedido;
    }

    @Transactional
    public Pedido cancelarPedido(UUID pedidoId) {
        Pedido pedido = buscarPorId(pedidoId);
        pedido.cancelar();
        pedido = pedidoRepository.save(pedido);

        auditService.registrar("CANCELAR_PEDIDO", "PEDIDO", pedidoId,
                "{\"status\":\"CANCELADO\"}");

        return pedido;
    }

    @Transactional(readOnly = true)
    public Pedido buscarPorId(UUID pedidoId) {
        return pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new IllegalArgumentException("PEDIDO_NAO_ENCONTRADO"));
    }

    @Transactional(readOnly = true)
    public Page<Pedido> listar(CanalPedido canalPedido, StatusPedido status, Pageable pageable) {
        return pedidoRepository.buscarComFiltros(canalPedido, status, pageable);
    }
}

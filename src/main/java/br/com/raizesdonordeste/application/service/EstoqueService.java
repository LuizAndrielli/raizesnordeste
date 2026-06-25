package br.com.raizesdonordeste.application.service;

import br.com.raizesdonordeste.domain.entity.Estoque;
import br.com.raizesdonordeste.domain.entity.MovimentacaoEstoque;
import br.com.raizesdonordeste.domain.entity.Unidade;
import br.com.raizesdonordeste.domain.entity.Produto;
import br.com.raizesdonordeste.domain.enums.TipoMovimentacaoEstoque;
import br.com.raizesdonordeste.domain.repository.EstoqueRepository;
import br.com.raizesdonordeste.domain.repository.MovimentacaoEstoqueRepository;
import br.com.raizesdonordeste.domain.repository.UnidadeRepository;
import br.com.raizesdonordeste.domain.repository.ProdutoRepository;
import br.com.raizesdonordeste.infrastructure.audit.AuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Gerencia o estoque por unidade.
 * Utiliza lock pessimista na verificação/reserva para evitar
 * condições de corrida em horários de pico (RNF05 - disponibilidade).
 */
@Service
public class EstoqueService {

    private final EstoqueRepository           estoqueRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final UnidadeRepository           unidadeRepository;
    private final ProdutoRepository           produtoRepository;
    private final AuditService                auditService;

    public EstoqueService(EstoqueRepository estoqueRepository,
                          MovimentacaoEstoqueRepository movimentacaoRepository,
                          UnidadeRepository unidadeRepository,
                          ProdutoRepository produtoRepository,
                          AuditService auditService) {
        this.estoqueRepository    = estoqueRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.unidadeRepository    = unidadeRepository;
        this.produtoRepository    = produtoRepository;
        this.auditService         = auditService;
    }

    public record ItemVerificacao(UUID produtoId, int quantidade) {}
    public record EntradaEstoqueRequest(UUID unidadeId, UUID produtoId,
                                        int quantidade, String motivo) {}

    /**
     * Verifica se todos os itens do pedido estão disponíveis em estoque.
     * Lança exceção com o produto faltante caso haja indisponibilidade.
     */
    @Transactional
    public void verificarEReservar(UUID unidadeId, List<ItemVerificacao> itens) {
        for (ItemVerificacao item : itens) {
            Estoque estoque = estoqueRepository
                    .findByUnidadeIdAndProdutoIdForUpdate(unidadeId, item.produtoId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "PRODUTO_SEM_ESTOQUE_NA_UNIDADE:" + item.produtoId()));

            if (!estoque.possuiQuantidadeSuficiente(item.quantidade())) {
                throw new IllegalStateException(
                        "ESTOQUE_INSUFICIENTE:" + item.produtoId() +
                        ":disponivel=" + estoque.getQuantidade() +
                        ":solicitado=" + item.quantidade());
            }

            estoque.reservar(item.quantidade());
            estoqueRepository.save(estoque);

            registrarMovimentacao(estoque, TipoMovimentacaoEstoque.SAIDA,
                    item.quantidade(), "Reserva para pedido");
        }
    }

    @Transactional
    public Estoque entradaEstoque(EntradaEstoqueRequest request) {
        Unidade unidade = unidadeRepository.findById(request.unidadeId())
                .orElseThrow(() -> new IllegalArgumentException("UNIDADE_NAO_ENCONTRADA"));

        Produto produto = produtoRepository.findById(request.produtoId())
                .orElseThrow(() -> new IllegalArgumentException("PRODUTO_NAO_ENCONTRADO"));

        Estoque estoque = estoqueRepository
                .findByUnidadeIdAndProdutoId(request.unidadeId(), request.produtoId())
                .orElseGet(() -> Estoque.builder()
                        .unidade(unidade)
                        .produto(produto)
                        .quantidade(0)
                        .build());

        estoque.repor(request.quantidade());
        estoque = estoqueRepository.save(estoque);

        registrarMovimentacao(estoque, TipoMovimentacaoEstoque.ENTRADA,
                request.quantidade(), request.motivo());

        auditService.registrar("ENTRADA_ESTOQUE", "ESTOQUE", estoque.getId(),
                String.format("{\"unidadeId\":\"%s\",\"produtoId\":\"%s\",\"quantidade\":%d}",
                        request.unidadeId(), request.produtoId(), request.quantidade()));

        return estoque;
    }

    @Transactional(readOnly = true)
    public List<Estoque> consultarPorUnidade(UUID unidadeId) {
        return estoqueRepository.findByUnidadeId(unidadeId);
    }

    private void registrarMovimentacao(Estoque estoque, TipoMovimentacaoEstoque tipo,
                                        int quantidade, String motivo) {
        MovimentacaoEstoque mov = MovimentacaoEstoque.builder()
                .estoque(estoque)
                .tipo(tipo)
                .quantidade(quantidade)
                .motivo(motivo)
                .build();
        movimentacaoRepository.save(mov);
    }
}

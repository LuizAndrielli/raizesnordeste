package br.com.raizesdonordeste.application.service;

import br.com.raizesdonordeste.domain.entity.Fidelidade;
import br.com.raizesdonordeste.domain.entity.HistoricoFidelidade;
import br.com.raizesdonordeste.domain.entity.Pedido;
import br.com.raizesdonordeste.domain.repository.FidelidadeRepository;
import br.com.raizesdonordeste.domain.repository.HistoricoFidelidadeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Gerencia o programa de fidelização da rede.
 * Participação exige consentimento LGPD registrado no cadastro do cliente.
 */
@Service
public class FidelidadeService {

    private final FidelidadeRepository          fidelidadeRepository;
    private final HistoricoFidelidadeRepository historicoRepository;

    public FidelidadeService(FidelidadeRepository fidelidadeRepository,
                              HistoricoFidelidadeRepository historicoRepository) {
        this.fidelidadeRepository = fidelidadeRepository;
        this.historicoRepository  = historicoRepository;
    }

    @Transactional
    public void acumularPontos(UUID clienteId, BigDecimal valorPedido, Pedido pedido) {
        fidelidadeRepository.findByClienteId(clienteId).ifPresent(fidelidade -> {
            fidelidade.acumularPontos(valorPedido);
            fidelidadeRepository.save(fidelidade);

            int pontos = valorPedido.setScale(0, java.math.RoundingMode.DOWN).intValueExact();
            registrarHistorico(fidelidade, pedido, pontos,
                    HistoricoFidelidade.TipoMovimentoFidelidade.ACUMULO);
        });
    }

    @Transactional
    public Fidelidade resgatar(UUID clienteId, int pontos) {
        Fidelidade fidelidade = fidelidadeRepository.findByClienteId(clienteId)
                .orElseThrow(() -> new IllegalArgumentException("FIDELIDADE_NAO_ENCONTRADA"));

        fidelidade.resgatar(pontos);
        fidelidade = fidelidadeRepository.save(fidelidade);

        registrarHistorico(fidelidade, null, pontos,
                HistoricoFidelidade.TipoMovimentoFidelidade.RESGATE);

        return fidelidade;
    }

    @Transactional(readOnly = true)
    public Fidelidade consultarSaldo(UUID clienteId) {
        return fidelidadeRepository.findByClienteId(clienteId)
                .orElseThrow(() -> new IllegalArgumentException("FIDELIDADE_NAO_ENCONTRADA"));
    }

    @Transactional(readOnly = true)
    public List<HistoricoFidelidade> consultarHistorico(UUID clienteId) {
        Fidelidade fidelidade = consultarSaldo(clienteId);
        return historicoRepository.findByFidelidadeIdOrderByCriadoEmDesc(fidelidade.getId());
    }

    private void registrarHistorico(Fidelidade fidelidade, Pedido pedido,
                                     int pontos, HistoricoFidelidade.TipoMovimentoFidelidade tipo) {
        HistoricoFidelidade historico = HistoricoFidelidade.builder()
                .fidelidade(fidelidade)
                .pedido(pedido)
                .pontos(pontos)
                .tipo(tipo)
                .build();
        historicoRepository.save(historico);
    }
}

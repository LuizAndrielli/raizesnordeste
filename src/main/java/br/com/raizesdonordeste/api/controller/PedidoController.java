package br.com.raizesdonordeste.api.controller;

import br.com.raizesdonordeste.application.service.PedidoService;
import br.com.raizesdonordeste.application.service.PedidoService.*;
import br.com.raizesdonordeste.domain.entity.Pedido;
import br.com.raizesdonordeste.domain.enums.CanalPedido;
import br.com.raizesdonordeste.domain.enums.StatusPedido;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/pedidos")
@Tag(name = "Pedidos", description = "Gestão de pedidos — fluxo crítico do sistema")
@SecurityRequirement(name = "Bearer Authentication")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    public record ItemPedidoDTO(
            @NotNull UUID produtoId,
            @Positive int quantidade) {}

    public record CriarPedidoDTO(
            @NotNull UUID unidadeId,
            UUID clienteId,
            @NotNull CanalPedido canalPedido,
            @NotEmpty List<ItemPedidoDTO> itens,
            @NotNull String formaPagamento) {}

    public record AtualizarStatusDTO(@NotNull StatusPedido status) {}

    public record PedidoResponseDTO(
            UUID id, String canalPedido, String status,
            String total, String formaPagamento,
            String criadoEm, int quantidadeItens) {

        public static PedidoResponseDTO de(Pedido p) {
            return new PedidoResponseDTO(
                    p.getId(),
                    p.getCanalPedido().name(),
                    p.getStatus().name(),
                    p.getTotal().toPlainString(),
                    p.getFormaPagamento().name(),
                    p.getCriadoEm().toString(),
                    p.getItens().size()
            );
        }
    }

    @PostMapping
    @Operation(summary = "Criar pedido",
               description = "Fluxo A: cria pedido → verifica estoque → processa pagamento mock → atualiza status")
    public ResponseEntity<PedidoResponseDTO> criar(@RequestBody @Valid CriarPedidoDTO dto) {
        List<ItemPedidoRequest> itens = dto.itens().stream()
                .map(i -> new ItemPedidoRequest(i.produtoId(), i.quantidade()))
                .toList();

        Pedido pedido = pedidoService.criarPedido(new CriarPedidoRequest(
                dto.unidadeId(), dto.clienteId(), dto.canalPedido(),
                itens, dto.formaPagamento()));

        return ResponseEntity.status(HttpStatus.CREATED).body(PedidoResponseDTO.de(pedido));
    }

    @GetMapping
    @Operation(summary = "Listar pedidos com filtros opcionais por canal e status (paginado)")
    public ResponseEntity<Page<PedidoResponseDTO>> listar(
            @RequestParam(required = false) CanalPedido canalPedido,
            @RequestParam(required = false) StatusPedido status,
            @PageableDefault(size = 20, sort = "criadoEm") Pageable pageable) {

        Page<PedidoResponseDTO> resultado = pedidoService
                .listar(canalPedido, status, pageable)
                .map(PedidoResponseDTO::de);

        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pedido por ID")
    public ResponseEntity<PedidoResponseDTO> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(PedidoResponseDTO.de(pedidoService.buscarPorId(id)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Atualizar status do pedido",
               description = "Transições: PAGO → EM_PREPARO → PRONTO → ENTREGUE. Perfis: COZINHA, ATENDENTE, GERENTE, ADMIN")
    public ResponseEntity<PedidoResponseDTO> atualizarStatus(
            @PathVariable UUID id,
            @RequestBody @Valid AtualizarStatusDTO dto) {
        return ResponseEntity.ok(PedidoResponseDTO.de(
                pedidoService.atualizarStatus(id, dto.status())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar pedido (apenas AGUARDANDO_PAGAMENTO)")
    public ResponseEntity<Void> cancelar(@PathVariable UUID id) {
        pedidoService.cancelarPedido(id);
        return ResponseEntity.noContent().build();
    }
}

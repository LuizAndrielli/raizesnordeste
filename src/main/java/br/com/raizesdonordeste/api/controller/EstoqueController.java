package br.com.raizesdonordeste.api.controller;

import br.com.raizesdonordeste.application.service.EstoqueService;
import br.com.raizesdonordeste.application.service.EstoqueService.*;
import br.com.raizesdonordeste.domain.entity.Estoque;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/estoque")
@Tag(name = "Estoque", description = "Controle de estoque por unidade — GERENTE e ADMIN")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasAnyRole('GERENTE','ADMIN')")
public class EstoqueController {

    private final EstoqueService estoqueService;

    public EstoqueController(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    public record EntradaEstoqueDTO(
            @NotNull UUID unidadeId,
            @NotNull UUID produtoId,
            @Positive int quantidade,
            @NotBlank String motivo) {}

    public record EstoqueResponseDTO(
            UUID id, UUID unidadeId, UUID produtoId,
            String nomeProduto, int quantidade, LocalDateTime atualizadoEm) {

        public static EstoqueResponseDTO de(Estoque e) {
            return new EstoqueResponseDTO(
                    e.getId(),
                    e.getUnidade().getId(),
                    e.getProduto().getId(),
                    e.getProduto().getNome(),
                    e.getQuantidade(),
                    e.getAtualizadoEm());
        }
    }

    @GetMapping("/unidades/{unidadeId}")
    @Operation(summary = "Consultar estoque completo de uma unidade")
    public ResponseEntity<List<EstoqueResponseDTO>> consultarPorUnidade(
            @PathVariable UUID unidadeId) {
        List<EstoqueResponseDTO> resultado = estoqueService
                .consultarPorUnidade(unidadeId)
                .stream()
                .map(EstoqueResponseDTO::de)
                .toList();
        return ResponseEntity.ok(resultado);
    }

    @PostMapping("/entrada")
    @Operation(summary = "Registrar entrada de estoque (reposição)")
    public ResponseEntity<EstoqueResponseDTO> entrada(
            @RequestBody @Valid EntradaEstoqueDTO dto) {
        Estoque estoque = estoqueService.entradaEstoque(
                new EntradaEstoqueRequest(
                        dto.unidadeId(), dto.produtoId(),
                        dto.quantidade(), dto.motivo()));
        return ResponseEntity.ok(EstoqueResponseDTO.de(estoque));
    }
}

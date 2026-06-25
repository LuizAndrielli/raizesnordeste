package br.com.raizesdonordeste.api.controller;

import br.com.raizesdonordeste.application.service.FidelidadeService;
import br.com.raizesdonordeste.domain.entity.Fidelidade;
import br.com.raizesdonordeste.domain.entity.HistoricoFidelidade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/fidelidade")
@Tag(name = "Fidelidade", description = "Programa de pontos — participação exige consentimento LGPD")
@SecurityRequirement(name = "Bearer Authentication")
public class FidelidadeController {

    private final FidelidadeService fidelidadeService;

    public FidelidadeController(FidelidadeService fidelidadeService) {
        this.fidelidadeService = fidelidadeService;
    }

    public record SaldoResponseDTO(UUID clienteId, int pontosSaldo, LocalDateTime atualizadoEm) {
        public static SaldoResponseDTO de(Fidelidade f) {
            return new SaldoResponseDTO(f.getCliente().getId(),
                    f.getPontosSaldo(), f.getAtualizadoEm());
        }
    }

    public record HistoricoResponseDTO(int pontos, String tipo, LocalDateTime criadoEm) {
        public static HistoricoResponseDTO de(HistoricoFidelidade h) {
            return new HistoricoResponseDTO(h.getPontos(), h.getTipo().name(), h.getCriadoEm());
        }
    }

    public record ResgateRequestDTO(@Positive int pontos) {}

    @GetMapping("/clientes/{clienteId}/saldo")
    @Operation(summary = "Consultar saldo de pontos do cliente")
    public ResponseEntity<SaldoResponseDTO> consultarSaldo(@PathVariable UUID clienteId) {
        return ResponseEntity.ok(SaldoResponseDTO.de(fidelidadeService.consultarSaldo(clienteId)));
    }

    @GetMapping("/clientes/{clienteId}/historico")
    @Operation(summary = "Consultar histórico de pontos do cliente")
    public ResponseEntity<List<HistoricoResponseDTO>> consultarHistorico(@PathVariable UUID clienteId) {
        return ResponseEntity.ok(fidelidadeService.consultarHistorico(clienteId)
                .stream().map(HistoricoResponseDTO::de).toList());
    }

    @PostMapping("/clientes/{clienteId}/resgatar")
    @Operation(summary = "Resgatar pontos do saldo do cliente")
    public ResponseEntity<SaldoResponseDTO> resgatar(
            @PathVariable UUID clienteId,
            @RequestBody @Valid ResgateRequestDTO dto) {
        return ResponseEntity.ok(SaldoResponseDTO.de(
                fidelidadeService.resgatar(clienteId, dto.pontos())));
    }
}

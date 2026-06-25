package br.com.raizesdonordeste.api.controller;

import br.com.raizesdonordeste.domain.entity.Unidade;
import br.com.raizesdonordeste.domain.enums.TipoOperacao;
import br.com.raizesdonordeste.domain.repository.UnidadeRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/unidades")
@Tag(name = "Unidades", description = "Gestão das unidades da rede Raízes do Nordeste — GET é público")
public class UnidadeController {

    private final UnidadeRepository unidadeRepository;

    public UnidadeController(UnidadeRepository unidadeRepository) {
        this.unidadeRepository = unidadeRepository;
    }

    public record UnidadeRequestDTO(
            @NotBlank String nome,
            @NotBlank String cnpj,
            @NotBlank String endereco,
            @NotNull TipoOperacao tipoOperacao,
            boolean ativa) {}

    public record UnidadeResponseDTO(
            UUID id, String nome, String cnpj,
            String endereco, String tipoOperacao, boolean ativa) {

        public static UnidadeResponseDTO de(Unidade u) {
            return new UnidadeResponseDTO(
                    u.getId(), u.getNome(), u.getCnpj(),
                    u.getEndereco(), u.getTipoOperacao().name(), u.isAtiva());
        }
    }

    @GetMapping
    @Operation(summary = "Listar todas as unidades (público)")
    public ResponseEntity<List<UnidadeResponseDTO>> listar() {
        return ResponseEntity.ok(unidadeRepository.findAll()
                .stream().map(UnidadeResponseDTO::de).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar unidade por ID (público)")
    public ResponseEntity<UnidadeResponseDTO> buscar(@PathVariable UUID id) {
        return unidadeRepository.findById(id)
                .map(u -> ResponseEntity.ok(UnidadeResponseDTO.de(u)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Cadastrar nova unidade — ADMIN ou GERENTE")
    public ResponseEntity<UnidadeResponseDTO> criar(@RequestBody @Valid UnidadeRequestDTO dto) {
        Unidade unidade = Unidade.builder()
                .nome(dto.nome())
                .cnpj(dto.cnpj())
                .endereco(dto.endereco())
                .tipoOperacao(dto.tipoOperacao())
                .ativa(dto.ativa())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UnidadeResponseDTO.de(unidadeRepository.save(unidade)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Atualizar unidade — ADMIN ou GERENTE")
    public ResponseEntity<UnidadeResponseDTO> atualizar(
            @PathVariable UUID id,
            @RequestBody @Valid UnidadeRequestDTO dto) {
        return unidadeRepository.findById(id).map(unidade -> {
            unidade.setNome(dto.nome());
            unidade.setCnpj(dto.cnpj());
            unidade.setEndereco(dto.endereco());
            unidade.setTipoOperacao(dto.tipoOperacao());
            unidade.setAtiva(dto.ativa());
            return ResponseEntity.ok(UnidadeResponseDTO.de(unidadeRepository.save(unidade)));
        }).orElse(ResponseEntity.notFound().build());
    }
}

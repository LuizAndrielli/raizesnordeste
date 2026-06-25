package br.com.raizesdonordeste.api.controller;

import br.com.raizesdonordeste.domain.entity.Produto;
import br.com.raizesdonordeste.domain.enums.CategoriaProduto;
import br.com.raizesdonordeste.domain.repository.ProdutoRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/produtos")
@Tag(name = "Produtos", description = "Gestão do cardápio de produtos — GET é público")
public class ProdutoController {

    private final ProdutoRepository produtoRepository;

    public ProdutoController(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    public record ProdutoRequestDTO(
            @NotBlank String nome,
            String descricao,
            @NotNull @Positive BigDecimal preco,
            @NotNull CategoriaProduto categoria,
            boolean disponivel,
            boolean sazonal,
            LocalDate vigenciaInicio,
            LocalDate vigenciaFim) {}

    public record ProdutoResponseDTO(
            UUID id, String nome, String descricao,
            BigDecimal preco, String categoria,
            boolean disponivel, boolean sazonal,
            LocalDate vigenciaInicio, LocalDate vigenciaFim,
            boolean estaDisponivel) {

        public static ProdutoResponseDTO de(Produto p) {
            return new ProdutoResponseDTO(
                    p.getId(), p.getNome(), p.getDescricao(),
                    p.getPreco(), p.getCategoria().name(),
                    p.isDisponivel(), p.isSazonal(),
                    p.getVigenciaInicio(), p.getVigenciaFim(),
                    p.estaDisponivel());
        }
    }

    @GetMapping
    @Operation(summary = "Listar todos os produtos (público, paginado)")
    public ResponseEntity<Page<ProdutoResponseDTO>> listar(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(produtoRepository.findAll(pageable).map(ProdutoResponseDTO::de));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar produto por ID (público)")
    public ResponseEntity<ProdutoResponseDTO> buscar(@PathVariable UUID id) {
        return produtoRepository.findById(id)
                .map(p -> ResponseEntity.ok(ProdutoResponseDTO.de(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Criar produto — ADMIN ou GERENTE")
    public ResponseEntity<ProdutoResponseDTO> criar(@RequestBody @Valid ProdutoRequestDTO dto) {
        Produto produto = Produto.builder()
                .nome(dto.nome())
                .descricao(dto.descricao())
                .preco(dto.preco())
                .categoria(dto.categoria())
                .disponivel(dto.disponivel())
                .sazonal(dto.sazonal())
                .vigenciaInicio(dto.vigenciaInicio())
                .vigenciaFim(dto.vigenciaFim())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ProdutoResponseDTO.de(produtoRepository.save(produto)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Atualizar produto — ADMIN ou GERENTE")
    public ResponseEntity<ProdutoResponseDTO> atualizar(
            @PathVariable UUID id,
            @RequestBody @Valid ProdutoRequestDTO dto) {
        return produtoRepository.findById(id).map(produto -> {
            produto.setNome(dto.nome());
            produto.setDescricao(dto.descricao());
            produto.setPreco(dto.preco());
            produto.setCategoria(dto.categoria());
            produto.setDisponivel(dto.disponivel());
            produto.setSazonal(dto.sazonal());
            produto.setVigenciaInicio(dto.vigenciaInicio());
            produto.setVigenciaFim(dto.vigenciaFim());
            return ResponseEntity.ok(ProdutoResponseDTO.de(produtoRepository.save(produto)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Remover produto — somente ADMIN")
    public ResponseEntity<Void> remover(@PathVariable UUID id) {
        if (!produtoRepository.existsById(id)) return ResponseEntity.notFound().build();
        produtoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

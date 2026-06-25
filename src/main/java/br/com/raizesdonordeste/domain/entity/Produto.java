package br.com.raizesdonordeste.domain.entity;

import br.com.raizesdonordeste.domain.enums.CategoriaProduto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Representa um produto do cardápio.
 * Produtos podem ser sazonais (ex.: período junino), com vigência
 * controlada por datas de início e fim.
 */
@Entity
@Table(name = "produtos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Produto {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String nome;

    @Column(length = 500)
    private String descricao;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoriaProduto categoria;

    @Column(nullable = false)
    private boolean disponivel;

    @Column(nullable = false)
    private boolean sazonal;

    @Column(name = "vigencia_inicio")
    private LocalDate vigenciaInicio;

    @Column(name = "vigencia_fim")
    private LocalDate vigenciaFim;

    /**
     * Verifica se o produto está disponível para venda, considerando
     * o status de disponibilidade e, quando sazonal, a vigência por data.
     */
    public boolean estaDisponivel() {
        if (!disponivel) {
            return false;
        }
        if (!sazonal) {
            return true;
        }
        return estaNoPeriodoVigente();
    }

    public boolean estaNoPeriodoVigente() {
        if (vigenciaInicio == null || vigenciaFim == null) {
            return true;
        }
        LocalDate hoje = LocalDate.now();
        return !hoje.isBefore(vigenciaInicio) && !hoje.isAfter(vigenciaFim);
    }
}

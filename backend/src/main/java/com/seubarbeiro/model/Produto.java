package com.seubarbeiro.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "produtos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Produto implements Identificavel {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    private String nome;
    private String tipo;

    @NotNull @DecimalMin("0")
    @Builder.Default
    private BigDecimal quantidadeEstoque = BigDecimal.ZERO;
    private String unidade;

    @NotNull @DecimalMin("0")
    @Builder.Default
    private BigDecimal custoUnitario = BigDecimal.ZERO;

    @NotNull @DecimalMin("0")
    @Builder.Default
    private BigDecimal estoqueMinimo = BigDecimal.ZERO;
}

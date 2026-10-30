package com.lumina.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "produtos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Produto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome")
    private String nome;
    private String tipo;

    @Builder.Default
    private BigDecimal quantidadeEstoque = BigDecimal.ZERO;
    private String unidade;
    private BigDecimal custoUnitario;
    private BigDecimal estoqueMinimo;
}

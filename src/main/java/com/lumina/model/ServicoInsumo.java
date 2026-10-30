package com.lumina.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

/** Quantidade de um produto consumida a cada execucao de um servico (baixa automatica de estoque). */
@Entity
@Table(name = "servico_insumos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ServicoInsumo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Servico servico;

    @ManyToOne(optional = false)
    private Produto produto;

    private BigDecimal quantidade;
}

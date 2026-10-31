package com.seubarbeiro.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "servicos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Servico implements Identificavel {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    private String nome;
    private String categoria;

    @NotNull @Min(5)
    private Integer duracaoMinutos;

    @NotNull @DecimalMin("0")
    private BigDecimal preco;

    @Builder.Default
    private Boolean ativo = true;

    @Valid
    @Builder.Default
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "servico_id")
    private List<ServicoInsumo> insumos = new ArrayList<>();
}

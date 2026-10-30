package com.lumina.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "servicos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Servico {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome")
    private String nome;
    private String categoria;

    @NotNull(message = "Informe a duracao")
    @Min(value = 5, message = "Duracao minima 5 minutos")
    private Integer duracaoMinutos;

    @NotNull(message = "Informe o preco")
    @DecimalMin(value = "0", message = "Preco invalido")
    private BigDecimal preco;

    @Builder.Default
    private Boolean ativo = true;
}

package com.lumina.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "profissionais")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Profissional {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome")
    private String nome;
    private String especialidade;

    @OneToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @DecimalMin(value = "0", message = "Comissao minima 0%")
    @DecimalMax(value = "100", message = "Comissao maxima 100%")
    @Builder.Default
    private BigDecimal comissaoPadrao = BigDecimal.ZERO;

    private String googleCalendarId;

    @Builder.Default
    private Boolean ativo = true;
}

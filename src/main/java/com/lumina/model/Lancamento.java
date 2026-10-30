package com.lumina.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "lancamentos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Lancamento {
    public static final String RECEITA = "RECEITA";
    public static final String DESPESA = "DESPESA";

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tipo;
    private String categoria;
    private String descricao;
    private BigDecimal valor;
    private LocalDate dataLancamento;

    @ManyToOne
    private Agendamento agendamento;
}

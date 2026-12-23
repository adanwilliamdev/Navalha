package com.seubarbeiro.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.*;

/** Dia sem atendimento. Sem barbeiro = barbearia fechada (feriado). */
@Entity @Table(name = "folgas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Folga {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long profissionalId;
    @NotNull private LocalDate data;
    private String motivo;
}

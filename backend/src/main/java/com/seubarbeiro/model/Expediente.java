package com.seubarbeiro.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalTime;
import lombok.*;

/** Horário de um barbeiro em um dia da semana (1 = segunda). */
@Entity @Table(name = "expedientes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Expediente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long profissionalId;
    @NotNull @Min(1) @Max(7)
    private Integer diaSemana;
    @NotNull private LocalTime inicio;
    @NotNull private LocalTime fim;
    private LocalTime pausaInicio;
    private LocalTime pausaFim;
}

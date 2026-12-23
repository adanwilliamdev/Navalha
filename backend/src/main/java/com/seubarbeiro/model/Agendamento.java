package com.seubarbeiro.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "agendamentos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Agendamento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Cliente cliente;

    @ManyToOne(optional = false)
    private Profissional profissional;

    @ManyToOne(optional = false)
    private Servico servico;

    private LocalDateTime dataHoraInicio;
    private LocalDateTime dataHoraFim;
    /** Preço combinado na marcação. */
    private java.math.BigDecimal preco;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Status status = Status.AGENDADO;

    /** Permite atendimento simultâneo com outro já marcado para o mesmo barbeiro. */
    @Builder.Default
    private Boolean encaixe = false;

    @Builder.Default
    private Boolean lembreteEnviado = false;
    private String googleEventId;

    public enum Status { AGENDADO, CONFIRMADO, CONCLUIDO, CANCELADO, FALTOU }
}

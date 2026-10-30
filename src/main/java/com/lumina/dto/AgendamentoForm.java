package com.lumina.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter
public class AgendamentoForm {
    @NotNull(message = "Selecione a cliente")
    private Long clienteId;

    @NotNull(message = "Selecione a profissional")
    private Long profissionalId;

    @NotNull(message = "Selecione o servico")
    private Long servicoId;

    @NotNull(message = "Informe data e hora")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dataHoraInicio;

    private boolean encaixe;
    private BigDecimal valorCobrado;
    private String observacoes;
}

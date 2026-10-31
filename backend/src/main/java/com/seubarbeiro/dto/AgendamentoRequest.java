package com.seubarbeiro.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record AgendamentoRequest(
        @NotNull Long clienteId,
        @NotNull Long profissionalId,
        @NotNull Long servicoId,
        @NotNull LocalDateTime inicio,
        Boolean encaixe) {}

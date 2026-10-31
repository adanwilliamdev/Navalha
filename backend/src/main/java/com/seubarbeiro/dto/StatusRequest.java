package com.seubarbeiro.dto;

import com.seubarbeiro.model.Agendamento;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull Agendamento.Status status) {}

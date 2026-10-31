package com.lumina.dto;

import com.lumina.model.Agendamento;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull Agendamento.Status status) {}

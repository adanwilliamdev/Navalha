package com.lumina.dto;

import com.lumina.model.Agendamento;
import com.lumina.model.Produto;
import java.math.BigDecimal;
import java.util.List;

/** receitaMes é nula para perfis sem acesso ao financeiro. */
public record DashboardResponse(
        long agendamentosHoje,
        long clientesAtivos,
        BigDecimal receitaMes,
        List<Agendamento> proximos,
        List<Produto> estoqueBaixo) {}

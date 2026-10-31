package com.seubarbeiro.dto;

import com.seubarbeiro.model.Agendamento;
import com.seubarbeiro.model.Produto;
import java.math.BigDecimal;
import java.util.List;

/** receitaMes é nula para perfis sem acesso ao financeiro. */
public record DashboardResponse(
        long agendamentosHoje,
        long clientesAtivos,
        BigDecimal receitaMes,
        List<Agendamento> proximos,
        List<Produto> estoqueBaixo) {}

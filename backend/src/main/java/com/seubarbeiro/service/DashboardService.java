package com.seubarbeiro.service;

import com.seubarbeiro.dto.DashboardResponse;
import com.seubarbeiro.model.Agendamento;
import com.seubarbeiro.model.Lancamento;
import com.seubarbeiro.repository.AgendamentoRepository;
import com.seubarbeiro.repository.ClienteRepository;
import com.seubarbeiro.repository.LancamentoRepository;
import com.seubarbeiro.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Service
public class DashboardService {

    private static final Set<Agendamento.Status> INATIVOS = Set.of(Agendamento.Status.CANCELADO, Agendamento.Status.FALTOU);

    private final AgendamentoRepository agendamentos;
    private final ClienteRepository clientes;
    private final LancamentoRepository lancamentos;
    private final ProdutoRepository produtos;

    public DashboardService(AgendamentoRepository agendamentos, ClienteRepository clientes,
                            LancamentoRepository lancamentos, ProdutoRepository produtos) {
        this.agendamentos = agendamentos;
        this.clientes = clientes;
        this.lancamentos = lancamentos;
        this.produtos = produtos;
    }

    @Transactional(readOnly = true)
    public DashboardResponse resumo(boolean incluirFinanceiro) {
        LocalDate hoje = LocalDate.now();
        LocalDateTime inicioDia = hoje.atStartOfDay();
        LocalDateTime fimDia = hoje.plusDays(1).atStartOfDay();

        long hojeQtd = agendamentos.countByDataHoraInicioBetweenAndStatusNotIn(inicioDia, fimDia, INATIVOS);
        BigDecimal receita = incluirFinanceiro
                ? lancamentos.somar(Lancamento.Tipo.RECEITA, hoje.withDayOfMonth(1), hoje.withDayOfMonth(hoje.lengthOfMonth()))
                : null;
        var proximos = agendamentos
                .findByDataHoraInicioBetweenOrderByDataHoraInicio(LocalDateTime.now(), fimDia.plusDays(2)).stream()
                .filter(a -> !INATIVOS.contains(a.getStatus()) && a.getStatus() != Agendamento.Status.CONCLUIDO)
                .limit(8).toList();
        return new DashboardResponse(hojeQtd, clientes.countByAtivoTrue(), receita, proximos, produtos.findAbaixoDoMinimo());
    }
}

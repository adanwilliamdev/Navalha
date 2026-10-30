package com.lumina.service;

import com.lumina.model.Agendamento;
import com.lumina.model.Lancamento;
import com.lumina.repository.AgendamentoRepository;
import com.lumina.repository.LancamentoRepository;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FinanceiroService {

    private final LancamentoRepository lancamentos;
    private final AgendamentoRepository agendamentos;

    @Getter @AllArgsConstructor
    public static class ComissaoLinha {
        private String profissional;
        private long atendimentos;
        private BigDecimal faturado;
        private BigDecimal comissao;
    }

    @Getter @AllArgsConstructor
    public static class Resumo {
        private BigDecimal receitas;
        private BigDecimal despesas;
        private BigDecimal comissoes;
        private BigDecimal saldo;
        private List<Lancamento> lancamentos;
        private List<ComissaoLinha> comissoesPorProfissional;
    }

    @Transactional(readOnly = true)
    public Resumo resumo(YearMonth mes) {
        LocalDate ini = mes.atDay(1);
        LocalDate fim = mes.atEndOfMonth();
        List<Lancamento> itens = lancamentos
                .findByDataLancamentoBetweenOrderByDataLancamentoDescIdDesc(ini, fim);

        BigDecimal receitas = soma(itens, Lancamento.RECEITA);
        BigDecimal despesas = soma(itens, Lancamento.DESPESA);

        List<Agendamento> concluidos = agendamentos.findByStatusAndDataHoraInicioBetween(
                Agendamento.CONCLUIDO, ini.atStartOfDay(), fim.plusDays(1).atStartOfDay().minusNanos(1));

        Map<String, long[]> contagem = new LinkedHashMap<>();
        Map<String, BigDecimal[]> valores = new LinkedHashMap<>();
        BigDecimal totalComissoes = BigDecimal.ZERO;
        for (Agendamento a : concluidos) {
            String nome = a.getProfissional().getNome();
            BigDecimal faturado = a.getValorCobrado() != null ? a.getValorCobrado() : BigDecimal.ZERO;
            BigDecimal comissao = a.getComissaoValor() != null ? a.getComissaoValor() : BigDecimal.ZERO;
            contagem.computeIfAbsent(nome, k -> new long[1])[0]++;
            BigDecimal[] v = valores.computeIfAbsent(nome, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            v[0] = v[0].add(faturado);
            v[1] = v[1].add(comissao);
            totalComissoes = totalComissoes.add(comissao);
        }
        List<ComissaoLinha> linhas = contagem.entrySet().stream()
                .map(e -> new ComissaoLinha(e.getKey(), e.getValue()[0],
                        valores.get(e.getKey())[0], valores.get(e.getKey())[1]))
                .toList();

        BigDecimal saldo = receitas.subtract(despesas).subtract(totalComissoes);
        return new Resumo(receitas, despesas, totalComissoes, saldo, itens, linhas);
    }

    @Transactional(readOnly = true)
    public BigDecimal receitaDoMes(YearMonth mes) {
        return soma(lancamentos.findByDataLancamentoBetweenOrderByDataLancamentoDescIdDesc(
                mes.atDay(1), mes.atEndOfMonth()), Lancamento.RECEITA);
    }

    private BigDecimal soma(List<Lancamento> itens, String tipo) {
        return itens.stream()
                .filter(l -> tipo.equals(l.getTipo()))
                .map(Lancamento::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

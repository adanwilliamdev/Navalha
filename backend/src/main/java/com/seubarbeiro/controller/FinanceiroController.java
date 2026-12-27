package com.seubarbeiro.controller;

import com.seubarbeiro.dto.ComissaoResumo;
import com.seubarbeiro.dto.ResumoFinanceiro;
import com.seubarbeiro.exception.NegocioException;
import com.seubarbeiro.model.Lancamento;
import com.seubarbeiro.repository.LancamentoRepository;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Acesso restrito à ADMINISTRADOR (ver SecurityConfig). */
@RestController
@RequestMapping("/api/financeiro")
public class FinanceiroController {

    private final LancamentoRepository lancamentos;

    public FinanceiroController(LancamentoRepository lancamentos) {
        this.lancamentos = lancamentos;
    }

    @GetMapping("/lancamentos")
    public List<Lancamento> listar(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate) {
        return lancamentos.findByDataBetweenOrderByDataDescIdDesc(de, ate);
    }

    @PostMapping("/lancamentos")
    @ResponseStatus(HttpStatus.CREATED)
    public Lancamento criar(@Valid @RequestBody Lancamento lancamento) {
        lancamento.setId(null);
        lancamento.setAgendamentoId(null);
        return lancamentos.save(lancamento);
    }

    @DeleteMapping("/lancamentos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        if (lancamentos.findById(id).map(l -> l.getAgendamentoId() != null).orElse(false)) {
            throw new NegocioException("Lançamento de atendimento: faça o estorno pela agenda.");
        }
        lancamentos.deleteById(id);
    }

    @GetMapping("/resumo")
    public ResumoFinanceiro resumo(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate) {
        BigDecimal receitas = lancamentos.somar(Lancamento.Tipo.RECEITA, de, ate);
        BigDecimal despesas = lancamentos.somar(Lancamento.Tipo.DESPESA, de, ate);
        return new ResumoFinanceiro(receitas, despesas, receitas.subtract(despesas));
    }

    @GetMapping("/comissoes")
    public List<ComissaoResumo> comissoes(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate) {
        return lancamentos.comissoesPorProfissional(de, ate);
    }
}

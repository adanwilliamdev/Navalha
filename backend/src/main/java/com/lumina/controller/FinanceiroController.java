package com.lumina.controller;

import com.lumina.dto.ComissaoResumo;
import com.lumina.dto.ResumoFinanceiro;
import com.lumina.model.Lancamento;
import com.lumina.repository.LancamentoRepository;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Acesso restrito à ADMINISTRADORA (ver SecurityConfig). */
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
        return lancamentos.save(lancamento);
    }

    @DeleteMapping("/lancamentos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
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

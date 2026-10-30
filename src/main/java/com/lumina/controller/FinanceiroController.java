package com.lumina.controller;

import com.lumina.model.Lancamento;
import com.lumina.repository.LancamentoRepository;
import com.lumina.service.FinanceiroService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Controller
@RequestMapping("/financeiro")
@RequiredArgsConstructor
public class FinanceiroController {

    private final FinanceiroService service;
    private final LancamentoRepository lancamentos;

    @GetMapping
    public String resumo(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes,
                         Model model) {
        YearMonth m = mes != null ? mes : YearMonth.now();
        model.addAttribute("mes", m);
        model.addAttribute("anterior", m.minusMonths(1));
        model.addAttribute("proximo", m.plusMonths(1));
        model.addAttribute("resumo", service.resumo(m));
        model.addAttribute("hoje", LocalDate.now());
        return "financeiro/resumo";
    }

    @PostMapping("/lancamentos")
    public String novo(@RequestParam String tipo, @RequestParam(required = false) String categoria,
                       @RequestParam String descricao, @RequestParam BigDecimal valor,
                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                       RedirectAttributes ra) {
        if (valor == null || valor.signum() <= 0 || descricao.isBlank()) {
            ra.addFlashAttribute("erro", "Informe descricao e um valor maior que zero.");
        } else {
            lancamentos.save(Lancamento.builder()
                    .tipo(Lancamento.RECEITA.equals(tipo) ? Lancamento.RECEITA : Lancamento.DESPESA)
                    .categoria(categoria)
                    .descricao(descricao.trim())
                    .valor(valor)
                    .dataLancamento(data)
                    .build());
            ra.addFlashAttribute("sucesso", "Lancamento registrado.");
        }
        return "redirect:/financeiro?mes=" + YearMonth.from(data);
    }

    @PostMapping("/lancamentos/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        var l = lancamentos.findById(id).orElseThrow();
        if (l.getAgendamento() != null) {
            ra.addFlashAttribute("erro", "Receitas de atendimentos nao podem ser excluidas.");
            return "redirect:/financeiro?mes=" + YearMonth.from(l.getDataLancamento());
        }
        lancamentos.delete(l);
        ra.addFlashAttribute("sucesso", "Lancamento excluido.");
        return "redirect:/financeiro?mes=" + YearMonth.from(l.getDataLancamento());
    }
}

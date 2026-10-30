package com.lumina.controller;

import com.lumina.model.Agendamento;
import com.lumina.repository.AgendamentoRepository;
import com.lumina.repository.ClienteRepository;
import com.lumina.repository.ProdutoRepository;
import com.lumina.service.FinanceiroService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.YearMonth;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final AgendamentoRepository agendamentos;
    private final ClienteRepository clientes;
    private final ProdutoRepository produtos;
    private final FinanceiroService financeiro;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {
        LocalDate hoje = LocalDate.now();
        var ini = hoje.atStartOfDay();
        var fim = hoje.plusDays(1).atStartOfDay().minusNanos(1);

        model.addAttribute("agendamentosHoje", agendamentos.countByDataHoraInicioBetweenAndStatusNot(
                ini, fim, Agendamento.CANCELADO));
        model.addAttribute("clientesAtivos", clientes.countByAtivoTrue());
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADORA"));
        if (admin) {
            model.addAttribute("receitaMes", financeiro.receitaDoMes(YearMonth.now()));
        }
        model.addAttribute("proximos", agendamentos.findByDataHoraInicioBetweenOrderByDataHoraInicio(ini, fim)
                .stream().filter(a -> !Agendamento.CANCELADO.equals(a.getStatus())).toList());
        model.addAttribute("estoqueBaixo", produtos.findEstoqueBaixo());
        return "dashboard/index";
    }
}

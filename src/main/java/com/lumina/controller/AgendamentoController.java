package com.lumina.controller;

import com.lumina.dto.AgendamentoForm;
import com.lumina.repository.ClienteRepository;
import com.lumina.repository.ProfissionalRepository;
import com.lumina.repository.ServicoRepository;
import com.lumina.service.AgendamentoService;
import com.lumina.service.RegraNegocioException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/agendamentos")
@RequiredArgsConstructor
public class AgendamentoController {

    private final AgendamentoService service;
    private final ClienteRepository clientes;
    private final ProfissionalRepository profissionais;
    private final ServicoRepository servicos;

    @GetMapping
    public String agenda(@RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data, Model model) {
        LocalDate dia = data != null ? data : LocalDate.now();
        model.addAttribute("dia", dia);
        model.addAttribute("anterior", dia.minusDays(1));
        model.addAttribute("proximo", dia.plusDays(1));
        model.addAttribute("agendamentos", service.listarDoDia(dia));
        return "agendamento/lista";
    }

    @GetMapping("/novo")
    public String novo(@RequestParam(required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data, Model model) {
        model.addAttribute("form", new AgendamentoForm());
        carregarOpcoes(model);
        return "agendamento/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("form") AgendamentoForm form, BindingResult br,
                         Model model, RedirectAttributes ra) {
        if (!br.hasErrors()) {
            try {
                service.criar(form);
                ra.addFlashAttribute("sucesso", "Agendamento criado.");
                return "redirect:/agendamentos?data=" + form.getDataHoraInicio().toLocalDate();
            } catch (RegraNegocioException e) {
                model.addAttribute("erro", e.getMessage());
            }
        }
        carregarOpcoes(model);
        return "agendamento/form";
    }

    @PostMapping("/{id}/confirmar")
    public String confirmar(@PathVariable Long id, @RequestParam String data, RedirectAttributes ra) {
        return executar(() -> service.confirmar(id), "Agendamento confirmado.", data, ra);
    }

    @PostMapping("/{id}/concluir")
    public String concluir(@PathVariable Long id, @RequestParam String data, RedirectAttributes ra) {
        return executar(() -> service.concluir(id),
                "Atendimento concluido: receita lancada e estoque atualizado.", data, ra);
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, @RequestParam String data, RedirectAttributes ra) {
        return executar(() -> service.cancelar(id), "Agendamento cancelado.", data, ra);
    }

    private String executar(Runnable acao, String sucesso, String data, RedirectAttributes ra) {
        try {
            acao.run();
            ra.addFlashAttribute("sucesso", sucesso);
        } catch (RegraNegocioException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/agendamentos?data=" + LocalDate.parse(data);
    }

    private void carregarOpcoes(Model model) {
        model.addAttribute("clientes", clientes.findByAtivoTrueOrderByNome());
        model.addAttribute("profissionais", profissionais.findByAtivoTrueOrderByNome());
        model.addAttribute("servicos", servicos.findByAtivoTrueOrderByNome());
    }
}

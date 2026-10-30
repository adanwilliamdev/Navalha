package com.lumina.controller;

import com.lumina.model.Cliente;
import com.lumina.repository.ClienteRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteRepository repo;

    @GetMapping
    public String listar(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("clientes", repo.findByAtivoTrueAndNomeContainingIgnoreCaseOrderByNome(q.trim()));
        model.addAttribute("q", q);
        return "cliente/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "cliente/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("cliente", repo.findById(id).orElseThrow());
        return "cliente/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("cliente") Cliente form, BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return "cliente/form";
        }
        Cliente c = form.getId() != null ? repo.findById(form.getId()).orElse(new Cliente()) : new Cliente();
        c.setNome(form.getNome());
        c.setTelefone(form.getTelefone());
        c.setEmail(form.getEmail() == null || form.getEmail().isBlank() ? null : form.getEmail());
        c.setObservacoes(form.getObservacoes());
        repo.save(c);
        ra.addFlashAttribute("sucesso", "Cliente salva com sucesso.");
        return "redirect:/clientes";
    }

    @PostMapping("/{id}/inativar")
    public String inativar(@PathVariable Long id, RedirectAttributes ra) {
        repo.findById(id).ifPresent(c -> {
            c.setAtivo(false);
            repo.save(c);
        });
        ra.addFlashAttribute("sucesso", "Cliente inativada.");
        return "redirect:/clientes";
    }
}

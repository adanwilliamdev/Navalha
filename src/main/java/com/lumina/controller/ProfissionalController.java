package com.lumina.controller;

import com.lumina.model.Profissional;
import com.lumina.repository.ProfissionalRepository;
import com.lumina.repository.UsuarioRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/profissionais")
@RequiredArgsConstructor
public class ProfissionalController {

    private final ProfissionalRepository repo;
    private final UsuarioRepository usuarios;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("profissionais", repo.findByAtivoTrueOrderByNome());
        return "profissional/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("profissional", new Profissional());
        model.addAttribute("usuarios", usuarios.findAllByOrderByNome());
        return "profissional/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("profissional", repo.findById(id).orElseThrow());
        model.addAttribute("usuarios", usuarios.findAllByOrderByNome());
        return "profissional/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("profissional") Profissional form, BindingResult br,
                         @RequestParam(required = false) Long usuarioId,
                         Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("usuarios", usuarios.findAllByOrderByNome());
            return "profissional/form";
        }
        Profissional p = form.getId() != null ? repo.findById(form.getId()).orElse(new Profissional()) : new Profissional();
        p.setNome(form.getNome());
        p.setEspecialidade(form.getEspecialidade());
        p.setComissaoPadrao(form.getComissaoPadrao() != null ? form.getComissaoPadrao() : BigDecimal.ZERO);
        p.setGoogleCalendarId(form.getGoogleCalendarId() == null || form.getGoogleCalendarId().isBlank()
                ? null : form.getGoogleCalendarId().trim());
        p.setUsuario(usuarioId != null ? usuarios.findById(usuarioId).orElse(null) : null);
        repo.save(p);
        ra.addFlashAttribute("sucesso", "Profissional salva com sucesso.");
        return "redirect:/profissionais";
    }

    @PostMapping("/{id}/inativar")
    public String inativar(@PathVariable Long id, RedirectAttributes ra) {
        repo.findById(id).ifPresent(p -> {
            p.setAtivo(false);
            repo.save(p);
        });
        ra.addFlashAttribute("sucesso", "Profissional inativada.");
        return "redirect:/profissionais";
    }
}

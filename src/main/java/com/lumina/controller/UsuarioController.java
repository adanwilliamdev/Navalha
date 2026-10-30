package com.lumina.controller;

import com.lumina.model.Usuario;
import com.lumina.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Set;

/** Gestao de usuarios de acesso (somente ADMINISTRADORA, via /admin/**). */
@Controller
@RequestMapping("/admin/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", repo.findAllByOrderByNome());
        model.addAttribute("perfis", Usuario.Perfil.values());
        return "admin/usuarios";
    }

    @PostMapping
    public String criar(@RequestParam String nome, @RequestParam String email, @RequestParam String senha,
                        @RequestParam(required = false) String telefone, @RequestParam Usuario.Perfil perfil,
                        RedirectAttributes ra) {
        if (nome.isBlank() || email.isBlank() || senha.length() < 6) {
            ra.addFlashAttribute("erro", "Preencha nome e e-mail; a senha precisa ter ao menos 6 caracteres.");
        } else if (repo.existsByEmailIgnoreCase(email.trim())) {
            ra.addFlashAttribute("erro", "Ja existe um usuario com esse e-mail.");
        } else {
            repo.save(Usuario.builder()
                    .nome(nome.trim())
                    .email(email.trim().toLowerCase())
                    .senha(encoder.encode(senha))
                    .telefone(telefone)
                    .perfis(new java.util.HashSet<>(Set.of(perfil)))
                    .build());
            ra.addFlashAttribute("sucesso", "Usuario criado.");
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}/alternar")
    public String alternarAtivo(@PathVariable Long id, RedirectAttributes ra) {
        repo.findById(id).ifPresent(u -> {
            u.setAtivo(!Boolean.TRUE.equals(u.getAtivo()));
            repo.save(u);
        });
        ra.addFlashAttribute("sucesso", "Status do usuario atualizado.");
        return "redirect:/admin/usuarios";
    }
}

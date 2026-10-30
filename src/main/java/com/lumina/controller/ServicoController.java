package com.lumina.controller;

import com.lumina.model.Servico;
import com.lumina.model.ServicoInsumo;
import com.lumina.repository.ProdutoRepository;
import com.lumina.repository.ServicoInsumoRepository;
import com.lumina.repository.ServicoRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/servicos")
@RequiredArgsConstructor
public class ServicoController {

    private final ServicoRepository repo;
    private final ServicoInsumoRepository insumos;
    private final ProdutoRepository produtos;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("servicos", repo.findByAtivoTrueOrderByNome());
        return "servico/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("servico", new Servico());
        return "servico/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("servico", repo.findById(id).orElseThrow());
        return "servico/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("servico") Servico form, BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return "servico/form";
        }
        Servico s = form.getId() != null ? repo.findById(form.getId()).orElse(new Servico()) : new Servico();
        s.setNome(form.getNome());
        s.setCategoria(form.getCategoria());
        s.setDuracaoMinutos(form.getDuracaoMinutos());
        s.setPreco(form.getPreco());
        repo.save(s);
        ra.addFlashAttribute("sucesso", "Servico salvo com sucesso.");
        return "redirect:/servicos";
    }

    @PostMapping("/{id}/inativar")
    public String inativar(@PathVariable Long id, RedirectAttributes ra) {
        repo.findById(id).ifPresent(s -> {
            s.setAtivo(false);
            repo.save(s);
        });
        ra.addFlashAttribute("sucesso", "Servico inativado.");
        return "redirect:/servicos";
    }

    // ---- Insumos consumidos por servico (baixa automatica de estoque) ----

    @GetMapping("/{id}/insumos")
    public String insumos(@PathVariable Long id, Model model) {
        model.addAttribute("servico", repo.findById(id).orElseThrow());
        model.addAttribute("insumos", insumos.findByServicoId(id));
        model.addAttribute("produtos", produtos.findAllByOrderByNome());
        return "servico/insumos";
    }

    @PostMapping("/{id}/insumos")
    public String adicionarInsumo(@PathVariable Long id, @RequestParam Long produtoId,
                                  @RequestParam BigDecimal quantidade, RedirectAttributes ra) {
        if (quantidade == null || quantidade.signum() <= 0) {
            ra.addFlashAttribute("erro", "Informe uma quantidade maior que zero.");
            return "redirect:/servicos/" + id + "/insumos";
        }
        insumos.save(ServicoInsumo.builder()
                .servico(repo.findById(id).orElseThrow())
                .produto(produtos.findById(produtoId).orElseThrow())
                .quantidade(quantidade)
                .build());
        ra.addFlashAttribute("sucesso", "Insumo adicionado.");
        return "redirect:/servicos/" + id + "/insumos";
    }

    @PostMapping("/{id}/insumos/{insumoId}/remover")
    public String removerInsumo(@PathVariable Long id, @PathVariable Long insumoId, RedirectAttributes ra) {
        insumos.deleteById(insumoId);
        ra.addFlashAttribute("sucesso", "Insumo removido.");
        return "redirect:/servicos/" + id + "/insumos";
    }
}

package com.lumina.controller;

import com.lumina.model.Produto;
import com.lumina.repository.ProdutoRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/estoque")
@RequiredArgsConstructor
public class EstoqueController {

    private final ProdutoRepository repo;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("produtos", repo.findAllByOrderByNome());
        return "estoque/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("produto", new Produto());
        return "estoque/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("produto", repo.findById(id).orElseThrow());
        return "estoque/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("produto") Produto form, BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return "estoque/form";
        }
        Produto p = form.getId() != null ? repo.findById(form.getId()).orElse(new Produto()) : new Produto();
        p.setNome(form.getNome());
        p.setTipo(form.getTipo());
        p.setUnidade(form.getUnidade());
        p.setCustoUnitario(form.getCustoUnitario());
        p.setEstoqueMinimo(form.getEstoqueMinimo());
        p.setQuantidadeEstoque(form.getQuantidadeEstoque() != null ? form.getQuantidadeEstoque() : BigDecimal.ZERO);
        repo.save(p);
        ra.addFlashAttribute("sucesso", "Produto salvo com sucesso.");
        return "redirect:/estoque";
    }

    /** Entrada de mercadoria (compra/reposicao). */
    @PostMapping("/{id}/entrada")
    public String entrada(@PathVariable Long id, @RequestParam BigDecimal quantidade, RedirectAttributes ra) {
        if (quantidade == null || quantidade.signum() <= 0) {
            ra.addFlashAttribute("erro", "Informe uma quantidade maior que zero.");
            return "redirect:/estoque";
        }
        Produto p = repo.findById(id).orElseThrow();
        BigDecimal atual = p.getQuantidadeEstoque() != null ? p.getQuantidadeEstoque() : BigDecimal.ZERO;
        p.setQuantidadeEstoque(atual.add(quantidade));
        repo.save(p);
        ra.addFlashAttribute("sucesso", "Entrada registrada em " + p.getNome() + ".");
        return "redirect:/estoque";
    }
}

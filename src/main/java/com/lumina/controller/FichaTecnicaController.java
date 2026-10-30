package com.lumina.controller;

import com.lumina.model.Cliente;
import com.lumina.model.FichaTecnica;
import com.lumina.model.FotoFicha;
import com.lumina.repository.ClienteRepository;
import com.lumina.repository.FichaTecnicaRepository;
import com.lumina.repository.FotoFichaRepository;
import com.lumina.service.RegraNegocioException;
import com.lumina.service.UploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/clientes/{clienteId}/ficha")
@RequiredArgsConstructor
public class FichaTecnicaController {

    private final ClienteRepository clientes;
    private final FichaTecnicaRepository fichas;
    private final FotoFichaRepository fotos;
    private final UploadService uploads;

    @GetMapping
    public String ver(@PathVariable Long clienteId, Model model) {
        Cliente cliente = clientes.findById(clienteId).orElseThrow();
        FichaTecnica ficha = fichas.findByClienteId(clienteId)
                .orElseGet(() -> FichaTecnica.builder().cliente(cliente).build());
        model.addAttribute("cliente", cliente);
        model.addAttribute("ficha", ficha);
        model.addAttribute("fotos", ficha.getId() != null
                ? fotos.findByFichaIdOrderByDataHoraDesc(ficha.getId()) : java.util.List.of());
        return "ficha-tecnica/ficha";
    }

    @PostMapping
    public String salvar(@PathVariable Long clienteId, @ModelAttribute("ficha") FichaTecnica form,
                         RedirectAttributes ra) {
        Cliente cliente = clientes.findById(clienteId).orElseThrow();
        FichaTecnica f = fichas.findByClienteId(clienteId)
                .orElseGet(() -> FichaTecnica.builder().cliente(cliente).build());
        f.setTipo(form.getTipo());
        f.setHistoricoQuimicas(form.getHistoricoQuimicas());
        f.setPorosidade(form.getPorosidade());
        f.setAlergias(form.getAlergias());
        f.setObservacoes(form.getObservacoes());
        fichas.save(f);
        ra.addFlashAttribute("sucesso", "Ficha tecnica salva.");
        return "redirect:/clientes/" + clienteId + "/ficha";
    }

    @PostMapping("/fotos")
    public String enviarFoto(@PathVariable Long clienteId, @RequestParam("arquivo") MultipartFile arquivo,
                             @RequestParam(defaultValue = "ANTES") String tipo,
                             @RequestParam(required = false) String legenda, RedirectAttributes ra) {
        try {
            Cliente cliente = clientes.findById(clienteId).orElseThrow();
            FichaTecnica ficha = fichas.findByClienteId(clienteId)
                    .orElseGet(() -> fichas.save(FichaTecnica.builder().cliente(cliente).build()));
            String nome = uploads.salvar(arquivo);
            fotos.save(FotoFicha.builder()
                    .ficha(ficha)
                    .tipo("DEPOIS".equals(tipo) ? "DEPOIS" : "ANTES")
                    .arquivo(nome)
                    .legenda(legenda)
                    .dataHora(LocalDateTime.now())
                    .build());
            ra.addFlashAttribute("sucesso", "Foto adicionada a galeria.");
        } catch (RegraNegocioException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        } catch (IOException e) {
            ra.addFlashAttribute("erro", "Nao foi possivel salvar a imagem.");
        }
        return "redirect:/clientes/" + clienteId + "/ficha";
    }

    @PostMapping("/fotos/{fotoId}/remover")
    public String removerFoto(@PathVariable Long clienteId, @PathVariable Long fotoId, RedirectAttributes ra) {
        fotos.findById(fotoId).ifPresent(f -> {
            try {
                java.nio.file.Files.deleteIfExists(uploads.getDir().resolve(f.getArquivo()));
            } catch (IOException ignored) {
                // arquivo ja removido: segue e apaga o registro
            }
            fotos.delete(f);
        });
        ra.addFlashAttribute("sucesso", "Foto removida.");
        return "redirect:/clientes/" + clienteId + "/ficha";
    }
}

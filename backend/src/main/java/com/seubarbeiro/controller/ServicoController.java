package com.seubarbeiro.controller;

import com.seubarbeiro.model.Servico;
import com.seubarbeiro.repository.ServicoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/servicos")
public class ServicoController extends CrudController<Servico> {

    private final ServicoRepository servicos;

    public ServicoController(ServicoRepository servicos) {
        super(servicos, "Serviço");
        this.servicos = servicos;
    }

    @Override
    protected List<Servico> listar(Map<String, String> filtros) {
        return servicos.findByNomeContainingIgnoreCase(filtros.getOrDefault("busca", ""), Sort.by("nome"));
    }
}

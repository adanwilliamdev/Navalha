package com.seubarbeiro.controller;

import com.seubarbeiro.model.FichaTecnica;
import com.seubarbeiro.repository.FichaTecnicaRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fichas-tecnicas")
public class FichaTecnicaController extends CrudController<FichaTecnica> {

    private final FichaTecnicaRepository fichas;

    public FichaTecnicaController(FichaTecnicaRepository fichas) {
        super(fichas, "Ficha técnica");
        this.fichas = fichas;
    }

    @Override
    protected List<FichaTecnica> listar(Map<String, String> filtros) {
        String clienteId = filtros.get("clienteId");
        if (clienteId == null || clienteId.isBlank()) return fichas.findAll();
        return fichas.findByClienteIdOrderByIdDesc(Long.valueOf(clienteId));
    }
}

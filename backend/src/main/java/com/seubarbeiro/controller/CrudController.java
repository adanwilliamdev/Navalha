package com.seubarbeiro.controller;

import com.seubarbeiro.exception.RecursoNaoEncontradoException;
import com.seubarbeiro.model.Identificavel;
import jakarta.validation.Valid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/** CRUD genérico: subclasses só definem o mapeamento e, se preciso, filtros e regras de atualização. */
public abstract class CrudController<T extends Identificavel> {

    protected final JpaRepository<T, Long> repo;
    private final String nomeRecurso;

    protected CrudController(JpaRepository<T, Long> repo, String nomeRecurso) {
        this.repo = repo;
        this.nomeRecurso = nomeRecurso;
    }

    protected List<T> listar(Map<String, String> filtros) {
        return repo.findAll();
    }

    /** Gancho para preservar campos que não vêm do JSON (ex.: vínculo com usuário). */
    protected void aoAtualizar(T atual, T novo) {}

    @GetMapping
    public List<T> list(@RequestParam Map<String, String> filtros) {
        return listar(filtros);
    }

    @GetMapping("/{id}")
    public T get(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException(nomeRecurso, id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public T create(@Valid @RequestBody T body) {
        body.setId(null);
        return repo.save(body);
    }

    @PutMapping("/{id}")
    @Transactional
    public T update(@PathVariable Long id, @Valid @RequestBody T body) {
        T atual = get(id);
        body.setId(id);
        aoAtualizar(atual, body);
        return repo.save(body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        get(id);
        repo.deleteById(id);
    }
}

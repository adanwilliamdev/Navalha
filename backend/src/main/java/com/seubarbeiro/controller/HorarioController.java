package com.seubarbeiro.controller;

import com.seubarbeiro.exception.*;
import com.seubarbeiro.model.*;
import com.seubarbeiro.repository.*;
import com.seubarbeiro.service.HorarioService;
import jakarta.validation.Valid;
import java.time.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/horarios")
public class HorarioController {
    private final ExpedienteRepository expedientes;
    private final FolgaRepository folgas;
    private final HorarioService horarios;
    private final ServicoRepository servicos;
    private final AgendamentoRepository agendamentos;

    public HorarioController(ExpedienteRepository expedientes, FolgaRepository folgas, HorarioService horarios,
                             ServicoRepository servicos, AgendamentoRepository agendamentos) {
        this.expedientes = expedientes;
        this.folgas = folgas;
        this.horarios = horarios;
        this.servicos = servicos;
        this.agendamentos = agendamentos;
    }

    @GetMapping("/expediente/{profissionalId}")
    public List<Expediente> expediente(@PathVariable Long profissionalId) {
        return expedientes.findByProfissionalIdOrderByDiaSemana(profissionalId);
    }

    /** Substitui a semana inteira do barbeiro. */
    @PutMapping("/expediente/{profissionalId}")
    @Transactional
    public List<Expediente> salvar(@PathVariable Long profissionalId, @RequestBody List<@Valid Expediente> dias) {
        for (Expediente e : dias) {
            boolean semPausa = e.getPausaInicio() == null && e.getPausaFim() == null;
            boolean pausaValida = e.getPausaInicio() != null && e.getPausaFim() != null
                    && e.getPausaInicio().isBefore(e.getPausaFim());
            if (e.getInicio() == null || e.getFim() == null || !e.getInicio().isBefore(e.getFim())
                    || !(semPausa || pausaValida)) {
                throw new NegocioException("Confira os horários: o início deve vir antes do fim.");
            }
            e.setId(null);
            e.setProfissionalId(profissionalId);
        }
        expedientes.deleteByProfissionalId(profissionalId);
        expedientes.flush();
        return expedientes.saveAll(dias);
    }

    @GetMapping("/folgas")
    public List<Folga> folgas() {
        return folgas.findByDataGreaterThanEqualOrderByData(LocalDate.now());
    }

    @PostMapping("/folgas")
    @ResponseStatus(HttpStatus.CREATED)
    public Folga criarFolga(@Valid @RequestBody Folga folga) {
        folga.setId(null);
        return folgas.save(folga);
    }

    @DeleteMapping("/folgas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerFolga(@PathVariable Long id) {
        folgas.deleteById(id);
    }

    /** Horários livres de 15 em 15 minutos (não consulta o Google Calendar). */
    @GetMapping("/livres")
    public List<String> livres(@RequestParam Long profissionalId, @RequestParam Long servicoId,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        int duracao = servicos.findById(servicoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Serviço", servicoId)).getDuracaoMinutos();
        var inativos = Set.of(Agendamento.Status.CANCELADO, Agendamento.Status.FALTOU);
        List<String> livres = new ArrayList<>();
        if (expedientes.findByProfissionalIdOrderByDiaSemana(profissionalId).isEmpty()) return livres;
        for (int m = 0; m + duracao < 24 * 60; m += 15) {
            LocalDateTime inicio = data.atStartOfDay().plusMinutes(m);
            LocalDateTime fim = inicio.plusMinutes(duracao);
            if (inicio.isAfter(LocalDateTime.now())
                    && horarios.impedimento(profissionalId, inicio, fim) == null
                    && agendamentos.contarConflitos(profissionalId, inicio, fim, inativos, -1L) == 0) {
                livres.add(inicio.toLocalTime().toString());
            }
        }
        return livres;
    }
}

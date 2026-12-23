package com.seubarbeiro.service;

import com.seubarbeiro.exception.NegocioException;
import com.seubarbeiro.model.Expediente;
import com.seubarbeiro.repository.*;
import java.time.*;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;

/** Regras de expediente e folga. Barbeiro sem nenhum expediente cadastrado não tem restrição de horário. */
@Service
public class HorarioService {
    private final ExpedienteRepository expedientes;
    private final FolgaRepository folgas;

    public HorarioService(ExpedienteRepository expedientes, FolgaRepository folgas) {
        this.expedientes = expedientes;
        this.folgas = folgas;
    }

    public void validar(Long profissionalId, LocalDateTime inicio, LocalDateTime fim) {
        String motivo = impedimento(profissionalId, inicio, fim);
        if (motivo != null) {
            throw new NegocioException(motivo + " Marque como encaixe para ignorar.");
        }
    }

    /** @return por que o intervalo não pode ser marcado, ou null se estiver liberado. */
    public String impedimento(Long profissionalId, LocalDateTime inicio, LocalDateTime fim) {
        boolean folga = folgas.findByData(inicio.toLocalDate()).stream()
                .anyMatch(f -> f.getProfissionalId() == null || Objects.equals(f.getProfissionalId(), profissionalId));
        if (folga) return "O barbeiro está de folga nessa data.";

        List<Expediente> semana = expedientes.findByProfissionalIdOrderByDiaSemana(profissionalId);
        if (semana.isEmpty()) return null;
        Expediente dia = semana.stream()
                .filter(e -> e.getDiaSemana() == inicio.getDayOfWeek().getValue()).findFirst().orElse(null);
        if (dia == null) return "O barbeiro não atende nesse dia da semana.";
        LocalTime de = inicio.toLocalTime();
        LocalTime ate = fim.toLocalTime();
        if (!fim.toLocalDate().equals(inicio.toLocalDate()) || de.isBefore(dia.getInicio()) || ate.isAfter(dia.getFim())) {
            return "Horário fora do expediente.";
        }
        if (dia.getPausaInicio() != null && de.isBefore(dia.getPausaFim()) && ate.isAfter(dia.getPausaInicio())) {
            return "Horário no intervalo do barbeiro.";
        }
        return null;
    }
}

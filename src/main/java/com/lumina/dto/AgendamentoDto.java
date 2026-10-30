package com.lumina.dto;

import com.lumina.model.Agendamento;

import java.time.LocalDateTime;

public record AgendamentoDto(Long id, String cliente, String profissional, String servico,
                             LocalDateTime inicio, LocalDateTime fim, String status, boolean encaixe) {

    public static AgendamentoDto de(Agendamento a) {
        return new AgendamentoDto(a.getId(), a.getCliente().getNome(), a.getProfissional().getNome(),
                a.getServico().getNome(), a.getDataHoraInicio(), a.getDataHoraFim(), a.getStatus(),
                Boolean.TRUE.equals(a.getEncaixe()));
    }
}

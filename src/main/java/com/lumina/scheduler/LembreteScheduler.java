package com.lumina.scheduler;

import com.lumina.integration.whatsapp.WhatsAppService;
import com.lumina.model.Agendamento;
import com.lumina.repository.AgendamentoRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Envia por WhatsApp o lembrete dos atendimentos do dia seguinte. */
@Component
@RequiredArgsConstructor
public class LembreteScheduler {

    private static final Logger log = LoggerFactory.getLogger(LembreteScheduler.class);

    private final AgendamentoRepository agendamentos;
    private final WhatsAppService whatsApp;

    @Scheduled(cron = "${lumina.scheduler.lembrete-cron}")
    @Transactional
    public void enviarLembretes() {
        LocalDate amanha = LocalDate.now().plusDays(1);
        List<Agendamento> lista = agendamentos.findByLembreteEnviadoFalseAndStatusInAndDataHoraInicioBetween(
                List.of(Agendamento.AGENDADO, Agendamento.CONFIRMADO),
                amanha.atStartOfDay(), amanha.plusDays(1).atStartOfDay().minusNanos(1));

        log.info("[Lumina] {} lembrete(s) a enviar para {}", lista.size(), amanha);
        for (Agendamento a : lista) {
            String msg = "Ola, %s! Lembrete do seu horario: %s amanha (%s) as %s com %s. Ate la!".formatted(
                    a.getCliente().getNome(), a.getServico().getNome(),
                    a.getDataHoraInicio().format(DateTimeFormatter.ofPattern("dd/MM")),
                    a.getDataHoraInicio().format(DateTimeFormatter.ofPattern("HH:mm")),
                    a.getProfissional().getNome());
            if (whatsApp.enviarMensagem(a.getCliente().getTelefone(), msg)) {
                a.setLembreteEnviado(true);
            }
        }
    }
}

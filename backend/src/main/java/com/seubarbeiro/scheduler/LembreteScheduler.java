package com.seubarbeiro.scheduler;

import com.seubarbeiro.integration.whatsapp.WhatsAppService;
import com.seubarbeiro.model.Agendamento;
import com.seubarbeiro.repository.AgendamentoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class LembreteScheduler {

    private static final Logger log = LoggerFactory.getLogger(LembreteScheduler.class);

    private final AgendamentoRepository agendamentos;
    private final WhatsAppService whatsApp;

    public LembreteScheduler(AgendamentoRepository agendamentos, WhatsAppService whatsApp) {
        this.agendamentos = agendamentos;
        this.whatsApp = whatsApp;
    }

    @Scheduled(cron = "${seubarbeiro.scheduler.lembrete-cron}")
    @Transactional
    public void enviarLembretes() {
        LocalDate amanha = LocalDate.now().plusDays(1);
        List<Agendamento> lista = agendamentos.findByDataHoraInicioBetweenAndStatusInAndLembreteEnviadoFalse(
                amanha.atStartOfDay(), amanha.plusDays(1).atStartOfDay(),
                List.of(Agendamento.Status.AGENDADO, Agendamento.Status.CONFIRMADO));
        log.info("Lembretes: {} agendamento(s) para {}", lista.size(), amanha);

        DateTimeFormatter hora = DateTimeFormatter.ofPattern("HH:mm");
        for (Agendamento a : lista) {
            var parametros = List.of(a.getCliente().getNome(), a.getDataHoraInicio().format(hora),
                    a.getServico().getNome(), a.getProfissional().getNome());
            if (whatsApp.enviarLembrete(a.getCliente().getTelefone(), parametros)) {
                a.setLembreteEnviado(true);
            }
        }
    }
}

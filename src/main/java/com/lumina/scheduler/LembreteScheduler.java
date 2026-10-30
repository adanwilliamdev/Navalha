package com.lumina.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LembreteScheduler {

    @Scheduled(cron = "${lumina.scheduler.lembrete-cron}")
    public void enviarLembretes() {
        System.out.println("[Lumina] Verificando agendamentos para lembretes...");
    }
}
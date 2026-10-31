package com.lumina.integration.google;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Ponto de integração com o Google Calendar. Ainda é um stub: o fluxo OAuth2 por profissional
 * precisa ser implementado antes de criar eventos de verdade.
 */
@Service
public class GoogleCalendarService {

    private static final Logger log = LoggerFactory.getLogger(GoogleCalendarService.class);

    @Value("${lumina.google.client-id}")
    private String clientId;

    @Value("${lumina.google.client-secret}")
    private String clientSecret;

    @Value("${lumina.google.redirect-uri}")
    private String redirectUri;

    /** @return id do evento criado, ou null enquanto a integração não estiver implementada. */
    public String criarEvento(String calendarId, String titulo, String inicio, String fim) {
        log.info("[Google Calendar - simulado] {} ({} -> {}) em {}", titulo, inicio, fim, calendarId);
        return null;
    }

    public void sincronizarBloqueios(String calendarId) {
        // TODO: importar eventos externos como bloqueios de agenda
    }
}

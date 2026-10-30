package com.lumina.integration.google;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GoogleCalendarService {

    @Value("${lumina.google.client-id}")
    private String clientId;

    @Value("${lumina.google.client-secret}")
    private String clientSecret;

    @Value("${lumina.google.redirect-uri}")
    private String redirectUri;

    public void criarEvento(String calendarId, String titulo, String inicio, String fim) {
        System.out.println("[Google Calendar] Evento: " + titulo);
    }

    public void sincronizarBloqueios(String calendarId) {
        // TODO
    }
}
package com.lumina.integration.google;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.CalendarScopes;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventDateTime;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * Cria/remove eventos no Google Calendar usando uma Service Account.
 * Cada profissional informa o ID da propria agenda e a compartilha (com permissao de edicao)
 * com o e-mail da service account. Falhas nunca derrubam o agendamento: apenas sao registradas em log.
 */
@Service
public class GoogleCalendarService {

    private static final Logger log = LoggerFactory.getLogger(GoogleCalendarService.class);

    private final boolean habilitado;
    private final String credenciais;
    private Calendar client;

    public GoogleCalendarService(@Value("${lumina.google.enabled:false}") boolean habilitado,
                                 @Value("${lumina.google.credentials-file}") String credenciais) {
        this.habilitado = habilitado;
        this.credenciais = credenciais;
    }

    /** @return o id do evento criado, ou null se a integracao estiver desligada/falhar. */
    public String criarEvento(String calendarId, String titulo, String descricao,
                              LocalDateTime inicio, LocalDateTime fim) {
        if (!habilitado || calendarId == null || calendarId.isBlank()) {
            return null;
        }
        try {
            ZoneId zona = ZoneId.systemDefault();
            Event evento = new Event().setSummary(titulo).setDescription(descricao);
            evento.setStart(new EventDateTime()
                    .setDateTime(new DateTime(inicio.atZone(zona).toInstant().toEpochMilli()))
                    .setTimeZone(zona.getId()));
            evento.setEnd(new EventDateTime()
                    .setDateTime(new DateTime(fim.atZone(zona).toInstant().toEpochMilli()))
                    .setTimeZone(zona.getId()));
            return client().events().insert(calendarId, evento).execute().getId();
        } catch (Exception e) {
            log.error("[Google Calendar] Falha ao criar evento: {}", e.getMessage());
            return null;
        }
    }

    public void removerEvento(String calendarId, String eventId) {
        if (!habilitado || calendarId == null || calendarId.isBlank() || eventId == null) {
            return;
        }
        try {
            client().events().delete(calendarId, eventId).execute();
        } catch (Exception e) {
            log.error("[Google Calendar] Falha ao remover evento: {}", e.getMessage());
        }
    }

    private synchronized Calendar client() throws Exception {
        if (client == null) {
            try (InputStream in = new FileInputStream(credenciais)) {
                GoogleCredentials cred = GoogleCredentials.fromStream(in)
                        .createScoped(List.of(CalendarScopes.CALENDAR));
                client = new Calendar.Builder(GoogleNetHttpTransport.newTrustedTransport(),
                        GsonFactory.getDefaultInstance(), new HttpCredentialsAdapter(cred))
                        .setApplicationName("Lumina ERP")
                        .build();
            }
        }
        return client;
    }
}

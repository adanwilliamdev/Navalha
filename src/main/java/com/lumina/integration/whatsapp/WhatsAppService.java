package com.lumina.integration.whatsapp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

/** Envio de mensagens de texto pela WhatsApp Cloud API (Meta). */
@Service
public class WhatsAppService {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppService.class);

    private final boolean habilitado;
    private final String apiUrl;
    private final String token;
    private final String phoneNumberId;
    private final RestClient http = RestClient.create();

    public WhatsAppService(@Value("${lumina.whatsapp.enabled:false}") boolean habilitado,
                           @Value("${lumina.whatsapp.api-url}") String apiUrl,
                           @Value("${lumina.whatsapp.token:}") String token,
                           @Value("${lumina.whatsapp.phone-number-id:}") String phoneNumberId) {
        this.habilitado = habilitado;
        this.apiUrl = apiUrl;
        this.token = token;
        this.phoneNumberId = phoneNumberId;
    }

    /** @return true se a mensagem foi aceita pela API. */
    public boolean enviarMensagem(String telefone, String mensagem) {
        String numero = normalizar(telefone);
        if (numero == null) {
            log.warn("[WhatsApp] Telefone invalido: {}", telefone);
            return false;
        }
        if (!habilitado) {
            log.info("[WhatsApp desabilitado] Para: {} | Msg: {}", numero, mensagem);
            return false;
        }
        try {
            http.post()
                    .uri(apiUrl + "/" + phoneNumberId + "/messages")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "messaging_product", "whatsapp",
                            "to", numero,
                            "type", "text",
                            "text", Map.of("body", mensagem)))
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (Exception e) {
            log.error("[WhatsApp] Falha ao enviar para {}: {}", numero, e.getMessage());
            return false;
        }
    }

    /** Mantem so digitos e adiciona o DDI 55 quando o numero vier sem ele. */
    static String normalizar(String telefone) {
        if (telefone == null) return null;
        String d = telefone.replaceAll("\\D", "");
        if (d.length() == 10 || d.length() == 11) d = "55" + d;
        return (d.length() >= 12 && d.length() <= 13) ? d : null;
    }
}

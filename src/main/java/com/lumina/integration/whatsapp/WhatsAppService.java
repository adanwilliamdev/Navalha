package com.lumina.integration.whatsapp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class WhatsAppService {

    @Value("${lumina.whatsapp.api-url}")
    private String apiUrl;

    @Value("${lumina.whatsapp.token}")
    private String token;

    @Value("${lumina.whatsapp.phone-number-id}")
    private String phoneNumberId;

    public void enviarMensagem(String telefone, String mensagem) {
        System.out.println("[WhatsApp] Para: " + telefone + " | Msg: " + mensagem);
    }
}
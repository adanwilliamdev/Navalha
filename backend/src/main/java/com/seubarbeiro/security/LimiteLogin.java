package com.seubarbeiro.security;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** Bloqueia a combinação e-mail + IP por 15 minutos após 5 tentativas erradas. Em memória: vale para uma única instância. */
@Component
public class LimiteLogin {
    private static final int MAXIMO = 5;
    private static final Duration JANELA = Duration.ofMinutes(15);

    private record Falhas(int total, Instant ultima) {
        boolean expirou() { return ultima.plus(JANELA).isBefore(Instant.now()); }
    }

    private final ConcurrentHashMap<String, Falhas> falhas = new ConcurrentHashMap<>();

    public boolean bloqueado(String email) {
        Falhas f = falhas.get(chave(email));
        return f != null && !f.expirou() && f.total() >= MAXIMO;
    }

    public void falhou(String email) {
        falhas.values().removeIf(Falhas::expirou);
        falhas.merge(chave(email), new Falhas(1, Instant.now()),
                (antiga, nova) -> new Falhas(antiga.total() + 1, nova.ultima()));
    }

    public void sucesso(String email) { falhas.remove(chave(email)); }

    private static String chave(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}

package com.api.aluguelsocial.security;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.OptionalLong;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginRateLimiter {

    private static final int MAX_TRACKED_KEYS = 10_000;

    private final int maxAttemptsLogin;
    private final int maxAttemptsIp;
    private final Duration window;
    private final ConcurrentHashMap<String, Deque<Instant>> tentativas = new ConcurrentHashMap<>();

    public LoginRateLimiter(RateLimitProperties properties) {
        this.maxAttemptsLogin = properties.maxAttempts() != null && properties.maxAttempts() > 0
                ? properties.maxAttempts() : 5;
        this.maxAttemptsIp = properties.maxAttemptsPerIp() != null && properties.maxAttemptsPerIp() > 0
                ? properties.maxAttemptsPerIp() : 20;
        this.window = properties.window() != null && !properties.window().isNegative()
                && !properties.window().isZero() ? properties.window() : Duration.ofMinutes(15);
    }

    public OptionalLong retryAfterSeconds(String ip, String login) {
        Instant agora = Instant.now();
        long aguardarLogin = aguardarSegundos(chaveLogin(login), maxAttemptsLogin, agora);
        long aguardarIp = aguardarSegundos(chaveIp(ip), maxAttemptsIp, agora);
        long maior = Math.max(aguardarLogin, aguardarIp);
        return maior > 0 ? OptionalLong.of(maior) : OptionalLong.empty();
    }

    public void registrarFalha(String ip, String login) {
        Instant agora = Instant.now();
        registrar(chaveLogin(login), agora);
        registrar(chaveIp(ip), agora);
        if (tentativas.size() > MAX_TRACKED_KEYS) {
            limparAntigos(agora);
        }
    }

    public void registrarSucesso(String ip, String login) {
        tentativas.remove(chaveLogin(login));
    }

    public void limpar() {
        tentativas.clear();
    }

    private void registrar(String chave, Instant agora) {
        tentativas.compute(chave, (k, deque) -> {
            Deque<Instant> fila = deque != null ? deque : new ArrayDeque<>();
            synchronized (fila) {
                descartarExpirados(fila, agora);
                fila.addLast(agora);
            }
            return fila;
        });
    }

    private long aguardarSegundos(String chave, int limite, Instant agora) {
        Deque<Instant> fila = tentativas.get(chave);
        if (fila == null) {
            return 0;
        }
        synchronized (fila) {
            descartarExpirados(fila, agora);
            if (fila.isEmpty()) {
                tentativas.remove(chave, fila);
                return 0;
            }
            if (fila.size() < limite) {
                return 0;
            }
            Instant liberaEm = fila.peekFirst().plus(window);
            long segundos = Duration.between(agora, liberaEm).toSeconds();
            return segundos > 0 ? segundos : 1;
        }
    }

    private void descartarExpirados(Deque<Instant> fila, Instant agora) {
        Instant limite = agora.minus(window);
        while (!fila.isEmpty() && !fila.peekFirst().isAfter(limite)) {
            fila.removeFirst();
        }
    }

    private void limparAntigos(Instant agora) {
        Instant limite = agora.minus(window);
        tentativas.entrySet().removeIf(entry -> {
            Deque<Instant> fila = entry.getValue();
            synchronized (fila) {
                descartarExpirados(fila, agora);
                return fila.isEmpty() || !fila.peekLast().isAfter(limite);
            }
        });
    }

    private static String chaveLogin(String login) {
        String normalizado = login == null ? "" : login.trim().toLowerCase(Locale.ROOT);
        return "login:" + normalizado;
    }

    private static String chaveIp(String ip) {
        return "ip:" + (ip == null ? "" : ip);
    }
}
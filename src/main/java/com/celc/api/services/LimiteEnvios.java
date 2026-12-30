package com.celc.api.services;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Limita os envios dos formulários públicos por hora. Os IPs ficam só na memória, até a hora virar. */
@Component
public class LimiteEnvios {

    static final int POR_ORIGEM = 5;
    static final int TOTAL = 60;
    private static final Duration JANELA = Duration.ofHours(1);

    private final Clock clock;
    private final Map<String, Integer> porOrigem = new HashMap<>();
    private int total;
    private Instant fimDaJanela = Instant.MIN;

    @Autowired
    public LimiteEnvios() {
        this(Clock.systemUTC());
    }

    LimiteEnvios(Clock clock) {
        this.clock = clock;
    }

    public synchronized void registrar(String origem) {
        Instant agora = clock.instant();
        if (!agora.isBefore(fimDaJanela)) {
            porOrigem.clear();
            total = 0;
            fimDaJanela = agora.plus(JANELA);
        }

        if (total >= TOTAL || porOrigem.getOrDefault(origem, 0) >= POR_ORIGEM) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Muitos envios. Tente mais tarde.");
        }
        total++;
        porOrigem.merge(origem, 1, Integer::sum);
    }
}

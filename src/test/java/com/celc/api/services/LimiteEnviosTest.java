package com.celc.api.services;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class LimiteEnviosTest {

    private static final Instant INICIO = Instant.parse("2030-01-01T00:00:00Z");
    private final Clock clock = mock(Clock.class);
    private final LimiteEnvios limite = new LimiteEnvios(clock);

    @Test
    void limitaCadaOrigemELiberaNaHoraSeguinte() {
        when(clock.instant()).thenReturn(INICIO);
        for (int i = 0; i < LimiteEnvios.POR_ORIGEM; i++) limite.registrar("a");
        assertThrows(ResponseStatusException.class, () -> limite.registrar("a"));
        assertDoesNotThrow(() -> limite.registrar("b"));

        when(clock.instant()).thenReturn(INICIO.plusSeconds(3600));
        assertDoesNotThrow(() -> limite.registrar("a"));
    }

    @Test
    void tetoGeralSeguraOrigensForjadas() {
        when(clock.instant()).thenReturn(INICIO);
        for (int i = 0; i < LimiteEnvios.TOTAL; i++) limite.registrar("origem-" + i);
        assertThrows(ResponseStatusException.class, () -> limite.registrar("outra"));
    }
}

package com.celc.api.dtos.Caixa;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.celc.api.models.types.StatusCaixa;

/** resumo vem nulo na listagem de caixas para evitar consultas por item. */
public record CaixaResponseDTO(
        Long id,
        Long operadorId,
        String operadorNome,
        StatusCaixa status,
        BigDecimal valorAbertura,
        LocalDateTime abertoEm,
        LocalDateTime fechadoEm,
        BigDecimal valorEsperado,
        BigDecimal valorContado,
        BigDecimal diferenca,
        String observacao,
        ResumoCaixaDTO resumo) {}

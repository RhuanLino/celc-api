package com.celc.api.dtos.Debito;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.celc.api.models.types.FormaPagamento;

public record PagamentoDebitoResponseDTO(
        Long id,
        Long debitoId,
        Long caixaId,
        Long operadorId,
        String operadorNome,
        FormaPagamento formaPagamento,
        BigDecimal valor,
        String observacao,
        LocalDateTime criadoEm) {}

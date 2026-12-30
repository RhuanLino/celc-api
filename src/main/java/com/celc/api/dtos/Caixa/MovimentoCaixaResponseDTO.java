package com.celc.api.dtos.Caixa;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.celc.api.models.types.TipoMovimentoCaixa;

public record MovimentoCaixaResponseDTO(
        Long id,
        TipoMovimentoCaixa tipo,
        BigDecimal valor,
        String motivo,
        Long usuarioId,
        String usuarioNome,
        LocalDateTime criadoEm) {}

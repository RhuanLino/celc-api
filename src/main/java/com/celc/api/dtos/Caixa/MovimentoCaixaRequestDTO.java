package com.celc.api.dtos.Caixa;

import java.math.BigDecimal;

import com.celc.api.models.types.TipoMovimentoCaixa;

public record MovimentoCaixaRequestDTO(TipoMovimentoCaixa tipo, BigDecimal valor, String motivo) {}

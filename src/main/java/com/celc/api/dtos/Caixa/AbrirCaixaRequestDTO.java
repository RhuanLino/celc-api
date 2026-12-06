package com.celc.api.dtos.Caixa;

import java.math.BigDecimal;

public record AbrirCaixaRequestDTO(BigDecimal valorAbertura, String observacao) {}

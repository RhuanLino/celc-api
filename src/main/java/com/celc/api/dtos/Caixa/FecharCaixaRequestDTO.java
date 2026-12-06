package com.celc.api.dtos.Caixa;

import java.math.BigDecimal;

/** valorContado: dinheiro físico contado na gaveta no fechamento. */
public record FecharCaixaRequestDTO(BigDecimal valorContado, String observacao) {}

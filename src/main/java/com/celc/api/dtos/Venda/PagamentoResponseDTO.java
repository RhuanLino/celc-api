package com.celc.api.dtos.Venda;

import java.math.BigDecimal;

import com.celc.api.models.types.FormaPagamento;

public record PagamentoResponseDTO(Long id, FormaPagamento formaPagamento, BigDecimal valor) {}

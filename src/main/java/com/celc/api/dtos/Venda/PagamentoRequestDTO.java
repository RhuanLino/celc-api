package com.celc.api.dtos.Venda;

import java.math.BigDecimal;

import com.celc.api.models.types.FormaPagamento;

public record PagamentoRequestDTO(FormaPagamento formaPagamento, BigDecimal valor) {}

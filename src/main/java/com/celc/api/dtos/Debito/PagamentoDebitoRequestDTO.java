package com.celc.api.dtos.Debito;

import java.math.BigDecimal;

import com.celc.api.models.types.FormaPagamento;

/** valor não pode passar do saldo do débito; A_PRAZO não é aceito. */
public record PagamentoDebitoRequestDTO(FormaPagamento formaPagamento, BigDecimal valor, String observacao) {}

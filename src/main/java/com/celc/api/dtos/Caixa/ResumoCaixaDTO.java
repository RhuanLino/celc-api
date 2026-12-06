package com.celc.api.dtos.Caixa;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.celc.api.models.types.FormaPagamento;

/**
 * Totais do caixa considerando apenas vendas FINALIZADAS.
 * dinheiroEsperado = valorAbertura + recebido em DINHEIRO - troco + suprimentos - sangrias.
 */
public record ResumoCaixaDTO(
        long quantidadeVendas,
        long quantidadeCanceladas,
        BigDecimal totalVendido,
        Map<FormaPagamento, BigDecimal> totalPorFormaPagamento,
        BigDecimal trocoTotal,
        BigDecimal totalSuprimentos,
        BigDecimal totalSangrias,
        BigDecimal dinheiroEsperado,
        List<MovimentoCaixaResponseDTO> movimentos) {}

package com.celc.api.dtos.Caixa;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.celc.api.dtos.Debito.PagamentoDebitoResponseDTO;
import com.celc.api.models.types.FormaPagamento;

/**
 * Totais do caixa considerando apenas vendas FINALIZADAS.
 * totalPorFormaPagamento: só vendas. recebimentosPorFormaPagamento: só quitação de débitos a prazo.
 * dinheiroEsperado = valorAbertura + vendas em DINHEIRO - troco + recebimentos de débito em DINHEIRO
 *                    + suprimentos - sangrias.
 */
public record ResumoCaixaDTO(
        long quantidadeVendas,
        long quantidadeCanceladas,
        BigDecimal totalVendido,
        Map<FormaPagamento, BigDecimal> totalPorFormaPagamento,
        BigDecimal trocoTotal,
        BigDecimal totalRecebimentosDebitos,
        Map<FormaPagamento, BigDecimal> recebimentosPorFormaPagamento,
        BigDecimal totalSuprimentos,
        BigDecimal totalSangrias,
        BigDecimal dinheiroEsperado,
        List<MovimentoCaixaResponseDTO> movimentos,
        List<PagamentoDebitoResponseDTO> recebimentosDebitos) {}
